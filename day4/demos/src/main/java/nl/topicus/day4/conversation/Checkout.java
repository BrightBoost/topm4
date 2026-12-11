package nl.topicus.day4.conversation;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.Conversation;
import jakarta.enterprise.context.ConversationScoped;
import jakarta.inject.Inject;
import java.io.Serializable;
import java.util.UUID;

// Conversation scope is passivating: the bean must be serializable.
@ConversationScoped
public class Checkout implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    Conversation conversation;

    private final String instanceId = UUID.randomUUID().toString();
    private String item;

    @PostConstruct
    void created() {
        System.out.println("Checkout created: " + instanceId);
    }

    @PreDestroy
    void destroyed() {
        System.out.println("Checkout destroyed: " + instanceId);
    }

    public String instanceId() {
        return instanceId;
    }

    public void addItem(String item) {
        this.item = item;
    }

    public String item() {
        return item;
    }

    public String begin() {
        // A conversation starts transient and normally ends with this request.
        // begin() promotes it so the same instance can be resumed later.
        conversation.begin();
        return conversation.getId();
    }

    public void end() {
        // end() makes it transient again; destruction happens at request end.
        conversation.end();
    }
}
