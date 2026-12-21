package com.mavasbel.template.controllers.web;

import com.mavasbel.template.domain.errors.BadInputError;
import com.mavasbel.template.domain.errors.MissingError;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public final class GreetingExceptionHandler {

    @ExceptionHandler(BadInputError.class)
    public ResponseEntity<Map<String, String>> badInput(BadInputError error) {
        return ResponseEntity.badRequest().body(Map.of("error", error.key()));
    }

    @ExceptionHandler(MissingError.class)
    public ResponseEntity<Map<String, String>> missing(MissingError error) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", error.key()));
    }

    @ExceptionHandler(GreetingNotFound.class)
    public ResponseEntity<Map<String, String>> notFound(GreetingNotFound error) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "error.not_found"));
    }
}
