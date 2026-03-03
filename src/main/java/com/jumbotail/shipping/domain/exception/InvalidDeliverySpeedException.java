package com.jumbotail.shipping.domain.exception;

public class InvalidDeliverySpeedException extends RuntimeException {
    public InvalidDeliverySpeedException(String message) {
        super(message);
    }
}
