package com.rafaelvincensi.backend.exception;

public class ServerMaxCapacityException extends RuntimeException {
    public ServerMaxCapacityException(String message) {
        super(message);
    }
}
