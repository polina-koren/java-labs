package org.example.domain.exception;

public class CarInventoryUnavailableException extends RuntimeException {

    public CarInventoryUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
