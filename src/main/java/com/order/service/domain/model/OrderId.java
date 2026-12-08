package com.order.service.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object inmutable que identifica un pedido.
 */

public record OrderId(UUID value) {

    public OrderId {
        Objects.requireNonNull(value, "El id del pedido no puede ser nulo");
    }

    /**
     * Genera un identificado nuevo y unico
     */
    public static OrderId generate(){
        return new OrderId(UUID.randomUUID());
    }

}
