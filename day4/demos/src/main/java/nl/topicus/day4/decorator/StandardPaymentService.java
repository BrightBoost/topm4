package nl.topicus.day4.decorator;

import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;

@ApplicationScoped
public class StandardPaymentService implements PaymentService {
    @Override
    public BigDecimal price(BigDecimal originalPrice) {
        System.out.println("Bean calculates the original price");
        return originalPrice;
    }
}
