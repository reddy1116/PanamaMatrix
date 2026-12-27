package com.example.demo.Controller;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.demo.service.PricingNotFoundException;


@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(PricingNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(PricingNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorBody(exception));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidInput(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(errorBody(exception));
    }

    private Map<String, Object> errorBody(RuntimeException exception) {
        return Map.of("timestamp", Instant.now(), "message", exception.getMessage());
    }
}