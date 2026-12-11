package nl.topicus.day4.interceptor;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OrderService {
    // Step 1: annotate a service method with the @Logged binding.
    @Logged
    public String placeOrder(String product) {
        System.out.println("Target places order for " + product);
        return "Order: " + product;
    }

    // Optional step 5: call the @Logged method from another method in the same bean.
    // Self-invocation behavior differs between CDI implementations, so run this on
    // the same implementation the group uses in the bonus exercise.
    public String placeTwoOrders(String product) {
        return placeOrder(product) + " / " + placeOrder(product);
    }
}
