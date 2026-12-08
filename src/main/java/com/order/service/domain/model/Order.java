package com.order.service.domain.model;

import com.order.service.domain.exception.InvalidOrderException;
import com.order.service.domain.exception.InvalidStateTransitionException;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class Order {

    private final OrderId id;
    private final String customerId;
    private final List<OrderItem> items;
    private final Money discount;
    private OrderStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    /**
     * Constructor privado: solo se llega aquí desde create(), que ya validó los datos.
     * Order fija por sí misma el id, el estado inicial y las fechas.
     */
    private Order(String customerId, List<OrderItem> items, Money discount) {
        Instant now = Instant.now();

        this.id = OrderId.generate();
        this.customerId = customerId;
        this.items = items;
        this.discount = discount;
        this.status = OrderStatus.CREATED;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Crea un pedido en estado CREATED, calculando el descuento con la estrategia dada.
     */
    public static Order create(String customerId, List<OrderItem> items, DiscountStrategy strategy) {
        // 1. Validaciones baratas primero (fail fast), cada una en un solo lugar
        if (customerId == null || customerId.isBlank()) {
            throw new InvalidOrderException("El id del cliente no puede ser nulo ni vacío");
        }
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderException("El pedido debe contener al menos un producto");
        }
        if (items.stream().anyMatch(Objects::isNull)) {
            throw new InvalidOrderException("El pedido no puede contener productos nulos");
        }
        Objects.requireNonNull(strategy, "La estrategia de descuento no puede ser nula");

        // 2. Copia defensiva: ya sabemos que no hay nulos, así que copyOf no fallará
        List<OrderItem> itemCopy = List.copyOf(items);

        // 3. Cálculos
        Money subtotal = calculateSubtotal(itemCopy);
        Money discount = Objects.requireNonNull(
                strategy.calculate(itemCopy, subtotal),
                "La estrategia devolvió un descuento nulo");

        // 4. El descuento no puede superar el subtotal
        if (!discount.currency().equals(subtotal.currency())) {
            throw new InvalidOrderException(
                    "La moneda del descuento debe ser la misma que la del subtotal");
        }

        if (discount.amount().compareTo(subtotal.amount()) > 0) {
            throw new InvalidOrderException("El descuento no puede superar el subtotal");
        }

        return new Order(customerId, itemCopy, discount);
    }

    public Money subtotal() {
        return calculateSubtotal(items);
    }

    public Money total() {
        return subtotal().subtract(discount);
    }

    private static Money calculateSubtotal(List<OrderItem> items) {
        Money zero = Money.zero(items.getFirst().unitPrice().currency());
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(zero, Money::add);
    }

    /**
     * Marcar pedido como pagado
     */
    public void pay() {
        transitionTo(OrderStatus.PAID);
    }

    /**
     * marcar pedido como enviado
     */
    public void ship() {
        transitionTo(OrderStatus.SHIPPED);
    }

    /**
     * cancela el pedido
     */
    public void cancel() {
        transitionTo(OrderStatus.CANCELLED);
    }

    private void transitionTo(OrderStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidStateTransitionException(status, target);
        }

        this.status = target;
        this.updatedAt = Instant.now();
    }

    public OrderId id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public List<OrderItem> items() {
        return items;
    }

    public Money discount() {
        return discount;
    }

    public OrderStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}