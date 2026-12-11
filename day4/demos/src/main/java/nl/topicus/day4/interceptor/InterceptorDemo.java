package nl.topicus.day4.interceptor;

import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;

public class InterceptorDemo {
    public static void main(String[] args) {
        // Real CDI container (Weld SE). Explicit discovery keeps the demos independent within the same project.
        Weld weld = new Weld().disableDiscovery()
                .addBeanClasses(OrderService.class, LoggingInterceptor.class);
        try (WeldContainer container = weld.initialize()) {
            OrderService service = container.select(OrderService.class).get();
            // Steps 1-4: edit LoggingInterceptor (@Priority and context.proceed()) and rerun.
            System.out.println("Caller receives: " + service.placeOrder("coffee"));

            // Optional step 5: uncomment to observe self-invocation (calling a @Logged method from
            // another method in the same bean). Behavior differs between CDI implementations, so
            // run this on the same implementation the group uses in the bonus.
            // System.out.println("Self-invocation receives: " + service.placeTwoOrders("coffee"));
        }
    }
}
