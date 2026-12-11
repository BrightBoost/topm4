package nl.topicus.day4.conversation;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.jboss.weld.context.bound.BoundConversationContext;
import org.jboss.weld.context.bound.BoundRequest;
import org.jboss.weld.context.bound.BoundRequestContext;
import org.jboss.weld.context.bound.BoundSessionContext;
import org.jboss.weld.context.bound.MutableBoundRequest;
import org.jboss.weld.environment.se.WeldContainer;

/**
 * Simulates the context management normally performed by a web container.
 * Weld's bound contexts and the backing maps are implementation-specific.
 */
public class SimulatedSession implements AutoCloseable {
    private final WeldContainer container;
    private final Map<String, Object> sessionData = new HashMap<>();
    private final BoundRequestContext requests;
    private final BoundSessionContext sessions;
    private final BoundConversationContext conversations;

    public SimulatedSession(WeldContainer container) {
        this.container = container;
        requests = container.select(BoundRequestContext.class).get();
        sessions = container.select(BoundSessionContext.class).get();
        conversations = container.select(BoundConversationContext.class).get();
    }

    public <T> T request(String conversationId, Function<Checkout, T> action) {
        // A new map per request; the session map survives across requests.
        Map<String, Object> requestData = new HashMap<>();
        BoundRequest boundRequest = new MutableBoundRequest(requestData, sessionData);
        requests.associate(requestData);
        requests.activate();
        try {
            sessions.associate(sessionData);
            sessions.activate();
            try {
                conversations.associate(boundRequest);
                try {
                    // null starts transient; an id resumes a long-running conversation.
                    conversations.activate(conversationId);
                    try {
                        return action.apply(container.select(Checkout.class).get());
                    } finally {
                        conversations.invalidate();
                        conversations.deactivate();
                    }
                } finally {
                    conversations.dissociate(boundRequest);
                }
            } finally {
                sessions.deactivate();
                sessions.dissociate(sessionData);
            }
        } finally {
            requests.invalidate();
            requests.deactivate();
            requests.dissociate(requestData);
        }
    }

    @Override
    public void close() {
        // With manually bound contexts, explicitly notify Weld of session destruction.
        conversations.destroy(sessionData);
        sessions.associate(sessionData);
        sessions.activate();
        try {
            sessions.invalidate();
            sessions.deactivate();
        } finally {
            sessions.dissociate(sessionData);
        }
    }
}
