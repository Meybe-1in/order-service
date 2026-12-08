package com.order.service.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class OrderIdTest {

    @Test
    void shouldCreateOrderIdWithValidUUID(){
        UUID uuid = UUID.randomUUID();
        OrderId orderId = new OrderId(uuid);
        assertEquals(uuid, orderId.value());
    }

    @Test
    void shouldRejectNullUUID(){
        assertThatThrownBy(() -> new OrderId(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("El id del pedido no puede ser nulo");
    }

    @Test
    void shouldGenerateNewOrderId(){
        OrderId orderId = OrderId.generate();

        assertThat(orderId).isNotNull();
        assertThat(orderId.value()).isNotNull();
    }

    @Test
    void shouldGenerateDifferentIds(){
        OrderId first = OrderId.generate();
        OrderId second = OrderId.generate();

        assertThat(first).isNotEqualTo(second);
    }
}
