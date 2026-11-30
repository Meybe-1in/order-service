package com.order.service.domain.discount;

import com.order.service.domain.model.Money;
import com.order.service.domain.model.OrderItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas unitarias de NoDiscount.
 * Verifican que la estrategia devuelve siempre un descuento de cero,
 * expresado en la misma moneda que el subtotal, con independencia de
 * los productos recibidos, y que rechaza un subtotal nulo.
 */
class NoDiscountTest {

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");

    private final NoDiscount discount = new NoDiscount();

    @Test
    void shouldReturnZeroInSubtotalCurrency() {
        Money subtotal = new Money(new BigDecimal("250.75"), EUR);

        assertThat(discount.calculate(List.of(), subtotal))
                .isEqualTo(Money.zero(EUR));
    }

    @Test
    void shouldIgnoreItems() {
        Money price = new Money(new BigDecimal("50.00"), USD);
        List<OrderItem> items = List.of(new OrderItem("P1", "Teclado", 2, price));
        Money subtotal = new Money(new BigDecimal("100.00"), USD);

        assertThat(discount.calculate(items, subtotal))
                .isEqualTo(Money.zero(USD));
    }

    @Test
    void shouldReturnZeroWhenSubtotalIsZero() {
        assertThat(discount.calculate(List.of(), Money.zero(USD)))
                .isEqualTo(Money.zero(USD));
    }

    @Test
    void shouldRejectNullSubtotal() {
        assertThatThrownBy(() -> discount.calculate(List.of(), null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("subtotal");
    }
}
