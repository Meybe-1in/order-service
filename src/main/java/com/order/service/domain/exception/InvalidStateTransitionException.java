package com.order.service.domain.exception;

import com.order.service.domain.model.OrderStatus;

/**
 * Se lanza cuando un pedido intenta realizar
 * una transicion de estado no permitida
 */

public class InvalidStateTransitionException extends DomainException {

    private final OrderStatus currentStatus;
    private final OrderStatus targetStatus;

    public InvalidStateTransitionException(
            OrderStatus currentStatus,
            OrderStatus targetStatus
    ) {
        super("No se permite cambiar el estado del pedido de "
                + currentStatus + " a " + targetStatus);
        this.currentStatus = currentStatus;
        this.targetStatus = targetStatus;
    }

    public OrderStatus currentStatus() {
        return currentStatus;
    }

    public OrderStatus targetStatus() {
        return targetStatus;
    }
}