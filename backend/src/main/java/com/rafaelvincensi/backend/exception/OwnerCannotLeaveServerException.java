package com.rafaelvincensi.backend.exception;

public class OwnerCannotLeaveServerException extends RuntimeException {
    public OwnerCannotLeaveServerException(String message) {
        super(message);
    }
}
