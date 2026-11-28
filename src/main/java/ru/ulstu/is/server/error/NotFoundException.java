package ru.ulstu.is.server.error;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String entity, String attribute, String value) {
        super(String.format("%s with %s [%s] is not found", entity, attribute, value));
    }
}
