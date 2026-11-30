package com.order.service.domain.exception;

import com.order.service.domain.model.OrderStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias de InvalidStateTransitionException.
 * Verifican la construcción de la excepción, el mensaje generado,
 * el acceso a los estados actual y destino, y su herencia de DomainException.
 */
class InvalidStateTransitionExceptionTest {

    @Test
    void shouldBuildExceptionWithCurrentAndTargetStatus() {
        // Arrange: definir los estados actual y destino de la transición.
        OrderStatus current = OrderStatus.CREATED;
        OrderStatus target = OrderStatus.SHIPPED;

        // Act: construir la excepción.
        InvalidStateTransitionException exception =
                new InvalidStateTransitionException(current, target);

        // Assert: comprobar que conserva ambos estados.
        assertThat(exception.currentStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(exception.targetStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void shouldIncludeCurrentAndTargetStatusInMessage() {
        // Arrange: definir los estados actual y destino de la transición.
        OrderStatus current = OrderStatus.PAID;
        OrderStatus target = OrderStatus.CREATED;

        // Act: construir la excepción.
        InvalidStateTransitionException exception =
                new InvalidStateTransitionException(current, target);

        // Assert: comprobar que el mensaje menciona ambos estados.
        assertThat(exception.getMessage())
                .contains(OrderStatus.PAID.name())
                .contains(OrderStatus.CREATED.name());
    }

    @Test
    void shouldReturnCurrentStatus() {
        // Arrange: definir los estados actual y destino de la transición.
        OrderStatus current = OrderStatus.SHIPPED;
        OrderStatus target = OrderStatus.PAID;

        // Act: construir la excepción.
        InvalidStateTransitionException exception =
                new InvalidStateTransitionException(current, target);

        // Assert: comprobar que devuelve el estado actual.
        assertThat(exception.currentStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void shouldReturnTargetStatus() {
        // Arrange: definir los estados actual y destino de la transición.
        OrderStatus current = OrderStatus.CANCELLED;
        OrderStatus target = OrderStatus.PAID;

        // Act: construir la excepción.
        InvalidStateTransitionException exception =
                new InvalidStateTransitionException(current, target);

        // Assert: comprobar que devuelve el estado destino.
        assertThat(exception.targetStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void shouldInheritFromDomainException() {
        // Arrange: definir los estados actual y destino de la transición.
        OrderStatus current = OrderStatus.CREATED;
        OrderStatus target = OrderStatus.CANCELLED;

        // Act: construir la excepción.
        InvalidStateTransitionException exception =
                new InvalidStateTransitionException(current, target);

        // Assert: comprobar que hereda de DomainException y RuntimeException.
        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }
}
