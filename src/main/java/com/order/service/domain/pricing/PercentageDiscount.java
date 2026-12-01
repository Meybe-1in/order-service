package com.order.service.domain.pricing;

import com.order.service.domain.exception.InvalidOrderException;
import com.order.service.domain.model.DiscountStrategy;
import com.order.service.domain.model.Money;
import com.order.service.domain.model.OrderItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public class PercentageDiscount implements DiscountStrategy {

    private final BigDecimal percentage;
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    public PercentageDiscount(BigDecimal percentage) {
        if (percentage == null
                || percentage.compareTo(BigDecimal.ZERO) < 0
                || percentage.compareTo(ONE_HUNDRED) > 0) {
            throw new InvalidOrderException("El porcentaje de descuento debe estar entre 0 y 100");
        }
        this.percentage = percentage;
    }


    @Override
    public Money calculate(List<OrderItem> items, Money subtotal) {
        Objects.requireNonNull(subtotal, "El subtotal no puede ser nulo");

        BigDecimal discountAmount = subtotal.amount()
                .multiply(percentage)
                .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
        return new Money(discountAmount, subtotal.currency());
    }
}
