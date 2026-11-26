package com.order.service.domain.exception;

/**
 * Se lanza cuando una operacion viola una regla de negocio
 * relacionada con el negocio
 */

public class InvalidOrderException extends DomainException{
    public InvalidOrderException(String message){
        super(message);
    }
}
