package com.order.service.domain.model;

import com.order.service.domain.exception.InvalidOrderException;
import com.order.service.domain.exception.InvalidStateTransitionException;
import com.order.service.domain.pricing.BulkDiscount;
import com.order.service.domain.pricing.NoDiscount;
import com.order.service.domain.pricing.PercentageDiscount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas unitarias de Order.
 * Verifican la creación con validaciones de entrada (cliente, productos,
 * estrategia y descuento), el cálculo de subtotal y total, la coherencia de
 * moneda y los límites del descuento respecto al subtotal, la copia defensiva
 * de los productos y las transiciones de estado (válidas, terminales e
 * inválidas sin efectos colaterales).
 */
class OrderTest {

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");

    @Test
    void shouldCreateOrderInCreatedStatusWithGeneratedId() {
        List<OrderItem> items = List.of(usdItem("P1", 2, "15.00"));

        Order order = Order.create("CUST-1", items, new NoDiscount());

        assertThat(order.id()).isNotNull();
        assertThat(order.customerId()).isEqualTo("CUST-1");
        assertThat(order.items()).containsExactlyElementsOf(items);
        assertThat(order.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.discount()).isEqualTo(Money.zero(USD));
        assertThat(order.subtotal()).isEqualTo(usd("30.00"));
        assertThat(order.total()).isEqualTo(usd("30.00"));
        assertThat(order.createdAt()).isNotNull();
        assertThat(order.updatedAt()).isEqualTo(order.createdAt());
    }

    @Test
    void shouldAssignDifferentIdsToDifferentOrders() {
        Order first = createdOrder();
        Order second = createdOrder();

        assertThat(first.id()).isNotEqualTo(second.id());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void shouldRejectNullOrBlankCustomerId(String customerId) {
        assertThatThrownBy(() ->
                Order.create(customerId, List.of(usdItem("P1", 1, "10.00")), new NoDiscount()))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("cliente");
    }

    @Test
    void shouldRejectNullItems() {
        assertThatThrownBy(() -> Order.create("CUST-1", null, new NoDiscount()))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("al menos un producto");
    }

    @Test
    void shouldRejectEmptyItems() {
        assertThatThrownBy(() -> Order.create("CUST-1", List.of(), new NoDiscount()))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("al menos un producto");
    }

    @Test
    void shouldRejectNullItemWithinItems() {
        List<OrderItem> items = new ArrayList<>();
        items.add(usdItem("P1", 1, "10.00"));
        items.add(null);

        assertThatThrownBy(() -> Order.create("CUST-1", items, new NoDiscount()))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("nulos");
    }

    @Test
    void shouldRejectNullStrategy() {
        assertThatThrownBy(() ->
                Order.create("CUST-1", List.of(usdItem("P1", 1, "10.00")), null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("estrategia");
    }

    @Test
    void shouldRejectNullDiscountReturnedByStrategy() {
        DiscountStrategy strategy = (items, subtotal) -> null;

        assertThatThrownBy(() ->
                Order.create("CUST-1", List.of(usdItem("P1", 1, "10.00")), strategy))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("descuento");
    }

    @Test
    void shouldRejectItemsWithDifferentCurrencies() {
        List<OrderItem> items = List.of(
                usdItem("P1", 1, "10.00"),
                new OrderItem("P2", "Product P2", 1, new Money(new BigDecimal("5.00"), EUR)));

        assertThatThrownBy(() -> Order.create("CUST-1", items, new NoDiscount()))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("monedas diferentes");
    }

    @Test
    void shouldRejectDiscountInDifferentCurrencyThanSubtotal() {
        DiscountStrategy strategy = (items, subtotal) -> Money.zero(EUR);

        assertThatThrownBy(() ->
                Order.create("CUST-1", List.of(usdItem("P1", 1, "10.00")), strategy))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("misma que la del subtotal");
    }

    @Test
    void shouldAllowDiscountEqualToSubtotal() {
        List<OrderItem> items = List.of(usdItem("P1", 1, "10.00"));
        DiscountStrategy fullDiscount = (i, subtotal) -> subtotal;

        Order order = Order.create("CUST-1", items, fullDiscount);

        assertThat(order.discount()).isEqualTo(usd("10.00"));
        assertThat(order.total()).isEqualTo(Money.zero(USD));
    }

    @Test
    void shouldRejectDiscountGreaterThanSubtotal() {
        DiscountStrategy tooMuch = (items, subtotal) -> subtotal.add(usd("0.01"));

        assertThatThrownBy(() ->
                Order.create("CUST-1", List.of(usdItem("P1", 1, "10.00")), tooMuch))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("superar el subtotal");
    }

    @Test
    void shouldSumLineTotalsIncludingCents() {
        // 19.99*3 = 59.97, 0.01*1 = 0.01, 2.55*2 = 5.10 -> 65.08
        List<OrderItem> items = List.of(
                usdItem("P1", 3, "19.99"),
                usdItem("P2", 1, "0.01"),
                usdItem("P3", 2, "2.55"));

        Order order = Order.create("CUST-1", items, new NoDiscount());

        assertThat(order.subtotal()).isEqualTo(usd("65.08"));
    }

    @Test
    void shouldCalculateTotalAsSubtotalMinusDiscount() {
        List<OrderItem> items = List.of(usdItem("P1", 2, "50.00"));
        DiscountStrategy tenOff = (i, subtotal) -> usd("10.00");

        Order order = Order.create("CUST-1", items, tenOff);

        assertThat(order.subtotal()).isEqualTo(usd("100.00"));
        assertThat(order.discount()).isEqualTo(usd("10.00"));
        assertThat(order.total()).isEqualTo(usd("90.00"));
    }

    @Test
    void shouldApplyRealBulkDiscountOverPercentageDiscount() {
        // subtotal 50.00 * 3 = 150.00; 3 unidades alcanzan el mínimo -> 10% -> 15.00
        List<OrderItem> items = List.of(usdItem("P1", 3, "50.00"));
        DiscountStrategy bulk = new BulkDiscount(3, new PercentageDiscount(new BigDecimal("10")));

        Order order = Order.create("CUST-1", items, bulk);

        assertThat(order.subtotal()).isEqualTo(usd("150.00"));
        assertThat(order.discount()).isEqualTo(usd("15.00"));
        assertThat(order.total()).isEqualTo(usd("135.00"));
    }

    @Test
    void shouldNotReflectExternalMutationOfProvidedItems() {
        List<OrderItem> mutableItems = new ArrayList<>();
        mutableItems.add(usdItem("P1", 1, "10.00"));

        Order order = Order.create("CUST-1", mutableItems, new NoDiscount());

        mutableItems.add(usdItem("P2", 1, "5.00"));

        assertThat(order.items()).hasSize(1);
        assertThat(order.subtotal()).isEqualTo(usd("10.00"));
    }

    @Test
    void shouldNotAllowModifyingItemsThroughGetter() {
        Order order = createdOrder();

        assertThatThrownBy(() -> order.items().add(usdItem("P2", 1, "5.00")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldTransitionThroughLifecycleFromCreatedToShipped() {
        Order order = createdOrder();
        Instant initialUpdatedAt = order.updatedAt();

        order.pay();
        assertThat(order.status()).isEqualTo(OrderStatus.PAID);

        order.ship();
        assertThat(order.status()).isEqualTo(OrderStatus.SHIPPED);
        // Limitación conocida: Order usa Instant.now() internamente y no un Clock
        // inyectable, por lo que esta aserción no distingue si updatedAt se
        // reescribió en la transición o quedó intacto (mismo instante). Una
        // comprobación exacta requeriría inyectar un Clock que avance. Por eso
        // se usa isAfterOrEqualTo y no isAfter: eliminar la asignación de
        // updatedAt no haría fallar este test.
        assertThat(order.updatedAt()).isAfterOrEqualTo(initialUpdatedAt);
    }

    @Test
    void shouldRejectPayingAlreadyPaidOrder() {
        Order order = paidOrder();
        Instant updatedBefore = order.updatedAt();

        assertThatThrownBy(order::pay)
                .isInstanceOf(InvalidStateTransitionException.class);

        assertThat(order.status()).isEqualTo(OrderStatus.PAID);
        assertThat(order.updatedAt()).isEqualTo(updatedBefore);
    }

    @Test
    void shouldCancelCreatedOrder() {
        Order order = createdOrder();

        order.cancel();

        assertThat(order.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldCancelPaidOrder() {
        Order order = paidOrder();

        order.cancel();

        assertThat(order.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldRejectShippingCreatedOrderWithoutChangingState() {
        Order order = createdOrder();
        Instant updatedBefore = order.updatedAt();

        assertThatThrownBy(order::ship)
                .isInstanceOfSatisfying(InvalidStateTransitionException.class, ex -> {
                    assertThat(ex.currentStatus()).isEqualTo(OrderStatus.CREATED);
                    assertThat(ex.targetStatus()).isEqualTo(OrderStatus.SHIPPED);
                });

        assertThat(order.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.updatedAt()).isEqualTo(updatedBefore);
    }

    @Test
    void shouldRejectAnyTransitionFromShipped() {
        Order order = shippedOrder();

        assertThatThrownBy(order::pay).isInstanceOf(InvalidStateTransitionException.class);
        assertThatThrownBy(order::ship).isInstanceOf(InvalidStateTransitionException.class);
        assertThatThrownBy(order::cancel).isInstanceOf(InvalidStateTransitionException.class);

        assertThat(order.status()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void shouldRejectAnyTransitionFromCancelled() {
        Order order = cancelledOrder();

        assertThatThrownBy(order::pay).isInstanceOf(InvalidStateTransitionException.class);
        assertThatThrownBy(order::ship).isInstanceOf(InvalidStateTransitionException.class);
        assertThatThrownBy(order::cancel).isInstanceOf(InvalidStateTransitionException.class);

        assertThat(order.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    private static Order createdOrder() {
        return Order.create("CUST-1", List.of(usdItem("P1", 1, "10.00")), new NoDiscount());
    }

    private static Order paidOrder() {
        Order order = createdOrder();
        order.pay();
        return order;
    }

    private static Order shippedOrder() {
        Order order = paidOrder();
        order.ship();
        return order;
    }

    private static Order cancelledOrder() {
        Order order = createdOrder();
        order.cancel();
        return order;
    }

    private static OrderItem usdItem(String productId, int quantity, String unitPrice) {
        return new OrderItem(productId, "Product " + productId, quantity,
                new Money(new BigDecimal(unitPrice), USD));
    }

    private static Money usd(String amount) {
        return new Money(new BigDecimal(amount), USD);
    }
}
