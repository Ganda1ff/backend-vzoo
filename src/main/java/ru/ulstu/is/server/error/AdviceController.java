package ru.ulstu.is.server.error;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AdviceController {
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<AdviceErrorBody> handleNotFound(NotFoundException ex) {
        return new ResponseEntity<>(new AdviceErrorBody(HttpStatus.NOT_FOUND.value(), ex.getMessage()),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidValueException.class)
    public ResponseEntity<AdviceErrorBody> handleNotFound(InvalidValueException ex) {
        return new ResponseEntity<>(new AdviceErrorBody(HttpStatus.UNPROCESSABLE_CONTENT.value(), ex.getMessage()),
                HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AdviceErrorBody> handleValidation(MethodArgumentNotValidException ex) {
        final String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return new ResponseEntity<>(new AdviceErrorBody(HttpStatus.BAD_REQUEST.value(), message),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<AdviceErrorBody> handleAuthentication(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AdviceErrorBody(401, "Неверный логин или пароль"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<AdviceErrorBody> handleStatus(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(new AdviceErrorBody(ex.getStatusCode().value(), ex.getReason()));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<AdviceErrorBody> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new AdviceErrorBody(405, "HTTP method not supported for this URL"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<AdviceErrorBody> handleAnyException(Exception ex) {
        return new ResponseEntity<>(new AdviceErrorBody(HttpStatus.INTERNAL_SERVER_ERROR.value(), ex.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
