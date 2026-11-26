package com.order.service.domain.model;

/**
 * Estados posibles de un pedido y sus transacciones permitidas
 */

public enum OrderStatus {
    CREATED,
    PAID,
    SHIPPED,
    CANCELLED;

    /**
     *Comprueba si el esatado actual puede cambiar al estado indicado
     *
     * @param target estado al que se desea cambiar
     * @return true si la transaccion esta permitida
     */

    public boolean canTransitionTo(OrderStatus target) {
        if (target == null) {
            return false;
        }

        return switch (this) {
            case CREATED -> target == PAID || target == CANCELLED;
            case PAID -> target == SHIPPED || target == CANCELLED;
            case SHIPPED, CANCELLED -> false;
        };
    }
}
