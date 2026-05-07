package com.kraft.core.common.error;

public class InvalidAesKeyException extends RuntimeException {
    public InvalidAesKeyException(String message) {
        super(message);
    }
    public InvalidAesKeyException(String message, Throwable cause) {
        super(message, cause);
    }
}
