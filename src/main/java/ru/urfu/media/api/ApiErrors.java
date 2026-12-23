package ru.urfu.media.api;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiErrors {
    public record Error(int status, String message) {}

    @ExceptionHandler(EntityNotFoundException.class)
    ResponseEntity<Error> missing(EntityNotFoundException ex) {
        return ResponseEntity.status(404).body(new Error(404, ex.getMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<Error> malformed() {
        return ResponseEntity.badRequest().body(new Error(400, "Invalid request format"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Error> invalid(MethodArgumentNotValidException ex) {
        var error = ex.getBindingResult().getFieldErrors().getFirst();
        return ResponseEntity.badRequest().body(new Error(400, error.getField() + " " + error.getDefaultMessage()));
    }

    @ExceptionHandler({HttpMediaTypeNotSupportedException.class, HttpRequestMethodNotSupportedException.class})
    ResponseEntity<Error> unsupported(ErrorResponse ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .headers(ex.getHeaders())
                .body(new Error(ex.getStatusCode().value(), ex.getBody().getDetail()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Error> invalidValue(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new Error(400, ex.getMessage()));
    }
}
