package com.order.service.domain.exception;

/**
 * Excepcion base para los errores de dominio
 */

public class DomainException extends RuntimeException{

    public DomainException(String message){
        super(message);
    }
}
