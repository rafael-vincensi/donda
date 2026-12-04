package com.rafaelvincensi.backend.exception;

public class ServerCapacityException extends RuntimeException {
    public ServerCapacityException(String message) {
        super(message);
    }
}
