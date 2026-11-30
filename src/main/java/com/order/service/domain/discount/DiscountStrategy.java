package com.order.service.domain.discount;

import com.order.service.domain.model.Money;
import com.order.service.domain.model.OrderItem;

import java.util.List;

/**
 * Contrato para las estrategias de descuento de pedidos
 */

public interface DiscountStrategy {

    /**
     * Calcula el descuento que se aplicara al pedido
     * @param items -> productos del pedido
     * @param subtotal -> importe total antes del descuento
     * @return -> importe del descuento
     */

    Money calculate(List<OrderItem> items, Money subtotal);
}
