package com.order.service.domain.pricing;

import com.order.service.domain.exception.InvalidOrderException;
import com.order.service.domain.model.DiscountStrategy;
import com.order.service.domain.model.Money;
import com.order.service.domain.model.OrderItem;

import java.util.List;
import java.util.Objects;

public class BulkDiscount implements DiscountStrategy {

    private final int minimumUnits;
    private final PercentageDiscount percentageDiscount;

    /**
     * Aplica el descuento cuando el pedido alcanza o supera minimumUnits unidades.
     */

    public BulkDiscount(int minimumUnits, PercentageDiscount percentageDiscount) {

        if (minimumUnits <= 0 ){
            throw new InvalidOrderException("La cantidad minima debe ser mayor que cero");
        }

        this.minimumUnits = minimumUnits;
        this.percentageDiscount = Objects.requireNonNull(percentageDiscount,"El descuento porcentual no puede ser nulo");

    }

    @Override
    public Money calculate(List<OrderItem> items, Money subtotal) {

        Objects.requireNonNull(items,"La lista de productos no puede ser nula");
        Objects.requireNonNull(subtotal, "El subtotal no puede ser nulo");

        long totalQuantity = items.stream()
                .mapToLong(OrderItem::quantity)
                .sum();

        if (totalQuantity >= minimumUnits) {
            return percentageDiscount.calculate(items, subtotal);
        }

        return Money.zero(subtotal.currency());
    }
}
