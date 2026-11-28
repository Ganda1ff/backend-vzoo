package ru.ulstu.is.server.error;

public class InvalidValueException extends RuntimeException {
    public InvalidValueException(String value) {
        super("Invalid: " + value);
    }

    public InvalidValueException() {
        super("Invalid value");
    }
}
