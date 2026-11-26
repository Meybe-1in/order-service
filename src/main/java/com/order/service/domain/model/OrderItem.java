package com.order.service.domain.model;

import com.order.service.domain.exception.InvalidOrderException;

/**
 * Value object que representa un producto dentro de un pedido
 * @param productId
 * @param productName
 * @param quantity
 * @param unitPrice
 */
public record OrderItem(String productId, String productName, int quantity, Money unitPrice) {

    /**
     * Valores invalidos
     */
    public OrderItem {
        if (productId == null || productId.isBlank()){
            throw new InvalidOrderException("El id del producto no puede ser nulo ni vacio");
        }

        if (productName == null || productName.isBlank()){
            throw new InvalidOrderException("El nombre de producto no puede ser nulo ni vacio");
        }

        if (quantity <= 0 ){
            throw new InvalidOrderException("La cantidad debe ser mayor que cero");
        }

        if (unitPrice == null){
            throw new InvalidOrderException("El precio unitario no puede ser nulo");
        }

    }

    /**
     * Calcula el importe total de esta linea del pedido
     */

    public Money lineTotal(){
        return unitPrice.multiply(quantity);

    }


}
