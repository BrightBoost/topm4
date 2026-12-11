package nl.topicus.day4.decorator;

import java.math.BigDecimal;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;

public class DecoratorDemo {
    public static void main(String[] args) {
        Weld weld = new Weld().disableDiscovery()
                .addBeanClasses(StandardPaymentService.class, DiscountPaymentService.class);
        try (WeldContainer container = weld.initialize()) {
            PaymentService payment = container.select(PaymentService.class).get();
            System.out.println("Final price: " + payment.price(new BigDecimal("100.00")));
        }
    }
}
