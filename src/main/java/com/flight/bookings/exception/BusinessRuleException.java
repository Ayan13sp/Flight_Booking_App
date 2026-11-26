package com.flight.bookings.exception;

/** Thrown when a request is valid but conflicts with the current state (e.g. booking an expired deal). */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
