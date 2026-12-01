package com.order.service.domain.pricing;

import com.order.service.domain.model.DiscountStrategy;
import com.order.service.domain.model.Money;
import com.order.service.domain.model.OrderItem;

import java.util.List;
import java.util.Objects;

public class NoDiscount implements DiscountStrategy {

    @Override
    public Money calculate(List<OrderItem> items, Money subtotal) {
        Objects.requireNonNull(subtotal, "El subtotal no puede ser nulo");
        return Money.zero(subtotal.currency());
    }
}
