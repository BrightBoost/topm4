package nl.topicus.day4.decorator;

import java.math.BigDecimal;

public interface PaymentService {
    BigDecimal price(BigDecimal originalPrice);
}
