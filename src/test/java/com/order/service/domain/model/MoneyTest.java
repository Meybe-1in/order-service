package com.order.service.domain.model;

import com.order.service.domain.exception.InvalidOrderException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {

    public static final Currency USD = Currency.getInstance("USD");
    public static final Currency EUR = Currency.getInstance("EUR");

    @Test
    void shouldCreateMoneyWithValidAmount() {
        Money money = new Money(new BigDecimal("10.50"), USD);

        assertThat(money.amount()).isEqualByComparingTo("10.50");
        assertThat(money.currency()).isEqualTo(USD);
    }

    @Test
    void shouldRejectNegativeAmountBeforeRounding() {
        BigDecimal amount = new BigDecimal("-0.004");

        assertThrows(
                InvalidOrderException.class,
                () -> new Money(amount, USD)
        );
    }

    @Test
    void shouldAllowZeroAmount() {
        Money money = new Money(
                BigDecimal.ZERO,
                USD
        );

        assertEquals(
                0,
                money.amount().compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldRejectNullAmount() {
        assertThatThrownBy(() -> new Money(null, USD))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThatThrownBy(() ->
                new Money(new BigDecimal("10.00"), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThatThrownBy(() ->
                new Money(new BigDecimal("-5.00"), USD))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldNormalizeAmountToTwoDecimalPlaces() {
        Money money = new Money(new BigDecimal("10"), USD);

        assertThat(money.amount())
                .isEqualTo(new BigDecimal("10.00"));
    }

    @Test
    void shouldRoundAmountUsingHalfUp() {
        Money money = new Money(new BigDecimal("10.005"), USD);

        assertThat(money.amount())
                .isEqualTo(new BigDecimal("10.01"));
    }

    @Test
    void shouldConsiderMoneyWithSameValueEqual() {
        Money first = new Money(new BigDecimal("10.0"), USD);
        Money second = new Money(new BigDecimal("10.00"), USD);

        assertThat(first).isEqualTo(second);
    }

    @Test
    void shouldCreateZeroMoney() {
        Money money = Money.zero(USD);

        assertThat(money.amount())
                .isEqualTo(new BigDecimal("0.00"));
        assertThat(money.currency()).isEqualTo(USD);
    }

    @Test
    void shouldAddMoney() {
        Money first = new Money(new BigDecimal("10.50"), USD);
        Money second = new Money(new BigDecimal("5.25"), USD);

        Money result = first.add(second);

        assertThat(result.amount())
                .isEqualByComparingTo("15.75");
    }

    @Test
    void shouldSubtractMoney() {
        Money first = new Money(new BigDecimal("20.00"), USD);
        Money second = new Money(new BigDecimal("5.50"), USD);

        Money result = first.subtract(second);

        assertThat(result.amount())
                .isEqualByComparingTo("14.50");
    }

    @Test
    void shouldMultiplyMoneyByQuantity() {
        Money money = new Money(new BigDecimal("12.50"), USD);

        Money result = money.multiply(3);

        assertThat(result.amount())
                .isEqualByComparingTo("37.50");
    }

    @Test
    void shouldRejectOperationsWithDifferentCurrencies() {
        Money dollars = new Money(new BigDecimal("10.00"), USD);
        Money euros = new Money(new BigDecimal("5.00"), EUR);

        assertThatThrownBy(() -> dollars.add(euros))
                .isInstanceOf(InvalidOrderException.class);

        assertThatThrownBy(() -> dollars.subtract(euros))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldRejectSubtractionWhenResultWouldBeNegative() {
        Money first = new Money(new BigDecimal("5.00"), USD);
        Money second = new Money(new BigDecimal("10.00"), USD);

        assertThatThrownBy(() -> first.subtract(second))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldRejectNegativeMultiplicationQuantity() {
        Money money = new Money(new BigDecimal("10.00"), USD);

        assertThatThrownBy(() -> money.multiply(-1))
                .isInstanceOf(InvalidOrderException.class);
    }
}
