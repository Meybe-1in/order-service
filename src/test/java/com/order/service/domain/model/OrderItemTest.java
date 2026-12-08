package com.order.service.domain.model;

import com.order.service.domain.exception.InvalidOrderException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static com.order.service.domain.model.MoneyTest.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderItemTest {
    public static final Money PRICE = new Money(new BigDecimal("15.00"), USD);

    @Test
    void shouldCreateOrderItemWithValidData() {

        OrderItem item = new OrderItem(
                "PROD-001",
                "Keyboard",
                2,
                PRICE
        );

        assertThat(item.productId()).isEqualTo("PROD-001");
        assertThat(item.productName()).isEqualTo("Keyboard");
        assertThat(item.quantity()).isEqualTo(2);
        assertThat(item.unitPrice()).isEqualTo(PRICE);
    }
    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void shouldRejectInvalidQuantity(int invalidQuantity) {
        assertThatThrownBy(() ->
                new OrderItem("PROD-001", "Keyboard", invalidQuantity, PRICE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectInvalidProductId(String invalidId) {
        assertThatThrownBy(() ->
                new OrderItem(invalidId, "Keyboard", 2, PRICE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectInvalidProductName(String invalidName) {
        assertThatThrownBy(() ->
                new OrderItem("PROD-001", invalidName, 2, PRICE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldRejectNullUnitPrice() {
        assertThatThrownBy(() ->
                new OrderItem("PROD-001", "keyboard", 2, null))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldCalculateLineTotal() {
        OrderItem item = new OrderItem(
                "PROD-001",
                "Keyboard",
                3,
                PRICE
        );

        assertThat(item.lineTotal()).isEqualTo(new Money(new BigDecimal("45.00"), USD));

    }

}
