package com.incidentcommander.common.exception;

public class SecurityViolationException extends RuntimeException {

    public SecurityViolationException(String message) {
        super(message);
    }
}
