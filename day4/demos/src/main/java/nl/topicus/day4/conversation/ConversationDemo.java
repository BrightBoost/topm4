package nl.topicus.day4.conversation;

import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;

public class ConversationDemo {
    public static void main(String[] args) {
        Weld weld = new Weld().disableDiscovery().addBeanClass(Checkout.class);
        try (WeldContainer container = weld.initialize();
             SimulatedSession session = new SimulatedSession(container)) {
            System.out.println("== Request 1: start a checkout");
            String id = session.request(null, checkout -> {
                checkout.addItem("coffee");
                String conversationId = checkout.begin();
                System.out.println("Long-running conversation: " + conversationId);
                return conversationId;
            });

            System.out.println("== Request 2: resume using the conversation id");
            session.request(id, checkout -> {
                System.out.println("Same checkout " + checkout.instanceId()
                        + ", item: " + checkout.item());
                return null;
            });

            System.out.println("== Separate request without the id");
            session.request(null, checkout -> {
                System.out.println("New transient checkout " + checkout.instanceId()
                        + ", item: " + checkout.item());
                return null;
            });

            System.out.println("== Request 3: resume and end the original checkout");
            session.request(id, checkout -> {
                System.out.println("Finishing: " + checkout.item());
                checkout.end();
                return null;
            });
        }
    }
}
