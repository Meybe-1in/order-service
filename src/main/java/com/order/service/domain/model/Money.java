package com.order.service.domain.model;

import com.order.service.domain.exception.InvalidOrderException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * value Object inmutable que representa una cantidad de dinero
 */

public record Money(BigDecimal amount, Currency currency) {

    public Money{
        Objects.requireNonNull(amount, "El monto no puedde ser nulo");
        Objects.requireNonNull(currency, "La moneda no puede ser nula");

        amount = amount.setScale(2, RoundingMode.HALF_UP);

        if (amount.compareTo(BigDecimal.ZERO) < 0){
            throw new InvalidOrderException(
                    "El monto no puede ser negativo"
            );
        }
    }

    /**
     * crea una cantidad de dinero igual a cero
     */
    public static Money zero(Currency currency){
        return new Money(BigDecimal.ZERO, currency);
    }

    /**
     * Suma dos cantidades de dinero de la misma moneda
     */
    public Money add(Money other){
        validateSameCurrency(other);

        return new Money(
                this.amount.add(other.amount),
                this.currency
        );
    }

    /**
     * Resta dos cantidades de dinero de la misma moneda
     * El resultado no puede ser negativo
     */
    public Money subtract(Money other){
        validateSameCurrency(other);
        BigDecimal result = this.amount.subtract(other.amount);

        if (result.compareTo(BigDecimal.ZERO) < 0){
            throw new InvalidOrderException(
                    "El resultado de la resta no puede ser negativo"
            );
        }
        return new Money(result, this.currency);
    }

    /**
     * Multiplica el monto por una cantidad entera no negativa
     */
    public Money multiply(int quantity){
        if (quantity < 0){
            throw new InvalidOrderException(
                    "La cantidad no puede ser negativa"
            );
        }

        return new Money(
                this.amount.multiply(BigDecimal.valueOf(quantity)),
                this.currency
        );
    }

    /**
     * Comprueba que ambas cantidades utilicen la misma moneda
     * @param other
     */

    private void validateSameCurrency(Money other) {
        Objects.requireNonNull(other, "El dinero no puede ser nulo");

        if (!this.currency.equals(other.currency)){
            throw new InvalidOrderException(
                    "No se pueden operar cantidades de monedas diferentes"
            );
        }

    }

}
