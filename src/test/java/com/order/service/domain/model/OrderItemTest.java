package com.order.service.domain.model;

import com.order.service.domain.exception.InvalidOrderException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.order.service.domain.model.MoneyTest.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderItemTest {
    public static final Money PRICE = new Money(new BigDecimal("15.00"), USD);

    @Test
    void shouldCreateOrderItemWithValidData(){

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

    @Test
    void shouldRejectZeroQuantity(){

        assertThatThrownBy(() ->
                new OrderItem("PROD-001", "Keyboard", 0, PRICE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldRejectNegativeQuantity(){
        assertThatThrownBy(() ->
                new OrderItem("PROD-001", "keyboard", -1, PRICE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldRejectEmptyProductId() {
        assertThatThrownBy(() ->
                new OrderItem("", "keyboard", 2, PRICE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldRejectBlankProductId() {
        assertThatThrownBy(() ->
                new OrderItem("    ", "keyboard", 2, PRICE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldRejectEmptyProductName() {
        assertThatThrownBy(() ->
                new OrderItem("PROD-001", "", 2, PRICE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void shouldRejectNullUnitPrice() {
        assertThatThrownBy(() ->
                new OrderItem("PROD-001", "keyboard", -1, null))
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

        assertThat(item.lineTotal().amount())
                .isEqualByComparingTo("45.00");

    }

    }
