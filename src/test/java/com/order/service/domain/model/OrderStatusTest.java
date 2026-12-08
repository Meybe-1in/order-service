
package com.order.service.domain.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @ParameterizedTest(name = "{0} -> {1} permitido: {2}")
    @CsvSource({
            "CREATED, PAID, true",
            "CREATED, SHIPPED, false",
            "CREATED, CANCELLED, true",
            "CREATED, CREATED, false",

            "PAID, CREATED, false",
            "PAID, SHIPPED, true",
            "PAID, CANCELLED, true",
            "PAID, PAID, false",

            "SHIPPED, CREATED, false",
            "SHIPPED, PAID, false",
            "SHIPPED, SHIPPED, false",
            "SHIPPED, CANCELLED, false",

            "CANCELLED, CREATED, false",
            "CANCELLED, PAID, false",
            "CANCELLED, SHIPPED, false",
            "CANCELLED, CANCELLED, false"
    })
    void shouldValidateStateTransitions(
            OrderStatus current,
            OrderStatus target,
            boolean expected
    ) {
        // Act
        boolean result = current.canTransitionTo(target);

        // Assert
        assertThat(result).isEqualTo(expected);
    }
}
