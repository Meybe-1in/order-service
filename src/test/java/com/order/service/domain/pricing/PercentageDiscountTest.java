package com.order.service.domain.pricing;

import com.order.service.domain.exception.InvalidOrderException;
import com.order.service.domain.model.Money;
import com.order.service.domain.model.OrderItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas unitarias de PercentageDiscount.
 * Verifican la validación del porcentaje en el constructor (rango 0-100),
 * el cálculo del descuento sobre el subtotal, el redondeo HALF_UP y la
 * conservación de la moneda del subtotal.
 */
class PercentageDiscountTest {

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");

    @ParameterizedTest
    @ValueSource(strings = {"0", "100", "15.5"})
    void shouldAcceptPercentageWithinRange(BigDecimal percentage) {
        assertThatCode(() -> new PercentageDiscount(percentage))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectNullPercentage() {
        assertThatThrownBy(() -> new PercentageDiscount(null))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("entre 0 y 100");
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-1", "100.01", "101"})
    void shouldRejectPercentageOutOfRange(BigDecimal percentage) {
        assertThatThrownBy(() -> new PercentageDiscount(percentage))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("entre 0 y 100");
    }

    @Test
    void shouldCalculatePercentageOfSubtotal() {
        Money subtotal = new Money(new BigDecimal("250.00"), EUR);
        // El descuento se calcula sobre el subtotal (250), no sobre las líneas (200).
        List<OrderItem> items = List.of(
                new OrderItem("P1", "Monitor", 2, new Money(new BigDecimal("100.00"), EUR)));

        Money discount = new PercentageDiscount(new BigDecimal("20")).calculate(items, subtotal);

        assertThat(discount).isEqualTo(new Money(new BigDecimal("50.00"), EUR));
    }

    @Test
    void shouldRoundDiscountHalfUp() {
        Money subtotal = new Money(new BigDecimal("10.01"), USD);

        Money discount = new PercentageDiscount(new BigDecimal("50")).calculate(List.of(), subtotal);

        assertThat(discount).isEqualTo(new Money(new BigDecimal("5.01"), USD));
    }

    @Test
    void shouldReturnZeroWhenPercentageIsZero() {
        Money subtotal = new Money(new BigDecimal("99.99"), USD);

        Money discount = new PercentageDiscount(BigDecimal.ZERO).calculate(List.of(), subtotal);

        assertThat(discount).isEqualTo(Money.zero(USD));
    }

    @Test
    void shouldReturnFullSubtotalWhenPercentageIsOneHundred() {
        Money subtotal = new Money(new BigDecimal("99.99"), USD);

        Money discount = new PercentageDiscount(new BigDecimal("100")).calculate(List.of(), subtotal);

        assertThat(discount).isEqualTo(subtotal);
    }

    @Test
    void shouldRejectNullSubtotal() {
        PercentageDiscount discount = new PercentageDiscount(new BigDecimal("10"));

        assertThatThrownBy(() -> discount.calculate(List.of(), null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("subtotal");
    }

    @Test
    void shouldRoundOnlyOnceWithFractionalPercentage() {
        // 0.32 * 1.5 % = 0.0048 -> debe quedar 0.00 (un solo redondeo)
        Money subtotal = new Money(new BigDecimal("0.32"), USD);

        Money discount = new PercentageDiscount(new BigDecimal("1.5"))
                .calculate(List.of(), subtotal);

        assertThat(discount).isEqualTo(Money.zero(USD));
    }

    @Test
    void shouldCalculateTenPercentOf3333() {
        Money subtotal = new Money(new BigDecimal("33.33"), USD);

        Money discount = new PercentageDiscount(BigDecimal.TEN).calculate(List.of(), subtotal);

        assertThat(discount).isEqualTo(new Money(new BigDecimal("3.33"), USD));
    }
}
