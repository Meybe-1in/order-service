package com.order.service.domain.pricing;

import com.order.service.domain.exception.InvalidOrderException;
import com.order.service.domain.model.Money;
import com.order.service.domain.model.OrderItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de BulkDiscount.
 * Verifican la validación del mínimo de unidades en el constructor, el rechazo
 * de entradas nulas y el comportamiento del cálculo en función de la suma de
 * cantidades: no aplicar descuento por debajo del mínimo y delegar en la
 * estrategia porcentual al alcanzarlo o superarlo.
 */
@ExtendWith(MockitoExtension.class)
class BulkDiscountTest {

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");

    @Mock
    private PercentageDiscount percentageDiscount;

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void shouldRejectNonPositiveMinimumUnits(int minimumUnits) {
        assertThatThrownBy(() -> new BulkDiscount(minimumUnits, percentageDiscount))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("mayor que cero");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, Integer.MAX_VALUE})
    void shouldAcceptPositiveMinimumUnits(int minimumUnits) {
        assertThatCode(() -> new BulkDiscount(minimumUnits, percentageDiscount))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectNullPercentageDiscount() {
        assertThatThrownBy(() -> new BulkDiscount(1, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("no puede ser nulo");
    }

    @Test
    void shouldRejectNullItems() {
        BulkDiscount bulkDiscount = new BulkDiscount(1, percentageDiscount);
        Money subtotal = new Money(new BigDecimal("100.00"), USD);

        assertThatThrownBy(() -> bulkDiscount.calculate(null, subtotal))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("productos");
        verifyNoInteractions(percentageDiscount);
    }

    @Test
    void shouldRejectNullSubtotal() {
        BulkDiscount bulkDiscount = new BulkDiscount(1, percentageDiscount);

        assertThatThrownBy(() -> bulkDiscount.calculate(List.of(), null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("subtotal");
        verifyNoInteractions(percentageDiscount);
    }

    @Test
    void shouldReturnZeroForEmptyItems() {
        BulkDiscount bulkDiscount = new BulkDiscount(1, percentageDiscount);
        Money subtotal = new Money(new BigDecimal("99.99"), EUR);

        Money discount = bulkDiscount.calculate(List.of(), subtotal);

        assertThat(discount).isEqualTo(Money.zero(EUR));
        verifyNoInteractions(percentageDiscount);
    }

    @Test
    void shouldReturnZeroWhenTotalQuantityIsOneBelowMinimum() {
        BulkDiscount bulkDiscount = new BulkDiscount(5, percentageDiscount);
        Money subtotal = new Money(new BigDecimal("100.00"), USD);
        List<OrderItem> items = List.of(item("P1", 2), item("P2", 2));

        Money discount = bulkDiscount.calculate(items, subtotal);

        assertThat(discount).isEqualTo(Money.zero(USD));
        verifyNoInteractions(percentageDiscount);
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 6})
    void shouldDelegateToPercentageDiscountWhenTotalQuantityReachesOrExceedsMinimum(int totalQuantity) {
        BulkDiscount bulkDiscount = new BulkDiscount(5, percentageDiscount);
        Money subtotal = new Money(new BigDecimal("100.00"), USD);
        List<OrderItem> items = itemsWithTotalQuantity(totalQuantity);
        Money expected = new Money(new BigDecimal("10.00"), USD);
        when(percentageDiscount.calculate(items, subtotal)).thenReturn(expected);

        Money discount = bulkDiscount.calculate(items, subtotal);

        assertThat(discount).isEqualTo(expected);
        verify(percentageDiscount).calculate(items, subtotal);
    }

    @Test
    void shouldApplyDiscountWhenTotalQuantityOverflowsIntSum() {
        BulkDiscount bulkDiscount = new BulkDiscount(100, percentageDiscount);
        Money subtotal = new Money(new BigDecimal("100.00"), USD);
        List<OrderItem> items = List.of(
                item("P1", Integer.MAX_VALUE),
                item("P2", Integer.MAX_VALUE));
        Money expected = new Money(new BigDecimal("10.00"), USD);
        when(percentageDiscount.calculate(items, subtotal)).thenReturn(expected);

        Money discount = bulkDiscount.calculate(items, subtotal);

        assertThat(discount)
                .as("la suma real supera cualquier mínimo; un desbordamiento int no debe desactivar el descuento")
                .isEqualTo(expected);
        verify(percentageDiscount).calculate(items, subtotal);
    }

    private static List<OrderItem> itemsWithTotalQuantity(int totalQuantity) {
        if (totalQuantity < 2) {
            return List.of(item("P1", totalQuantity));
        }

        int firstQuantity = totalQuantity / 2;

        return List.of(
                item("P1", firstQuantity),
                item("P2", totalQuantity - firstQuantity)
        );
    }

    private static OrderItem item(String productId, int quantity) {
        return new OrderItem(productId, "Producto " + productId, quantity,
                new Money(new BigDecimal("10.00"), USD));
    }

    @Test
    void shouldApplyRealPercentageWhenMinimumIsReached() {
        BulkDiscount bulk = new BulkDiscount(5, new PercentageDiscount(BigDecimal.TEN));
        Money subtotal = new Money(new BigDecimal("100.00"), USD);

        Money discount = bulk.calculate(List.of(item("P1", 5)), subtotal);

        assertThat(discount).isEqualTo(new Money(new BigDecimal("10.00"), USD));
    }
}
