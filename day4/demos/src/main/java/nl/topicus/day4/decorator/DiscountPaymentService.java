package nl.topicus.day4.decorator;

import jakarta.annotation.Priority;
import jakarta.decorator.Decorator;
import jakarta.decorator.Delegate;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import jakarta.interceptor.Interceptor;
import java.math.BigDecimal;

@Decorator
@Priority(Interceptor.Priority.APPLICATION)
public abstract class DiscountPaymentService implements PaymentService {
    @Inject
    @Delegate
    @Any
    PaymentService delegate;

    @Override
    public BigDecimal price(BigDecimal originalPrice) {
        // The decorator knows the business type; an interceptor need not.
        BigDecimal price = delegate.price(originalPrice);
        System.out.println("Decorator applies a 10% discount");
        return price.multiply(new BigDecimal("0.90"));
    }
}
