/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 4 - Web Service API
 * File: VehicleApiExceptionHandler.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Handles REST API validation errors and returns
 * readable JSON responses with appropriate HTTP status codes.
 */

package ca.hccis.squash.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(assignableTypes = VehicleService.class)
public class VehicleApiExceptionHandler {

    /**
     * Returns HTTP 400 and field-specific validation messages
     * when invalid vehicle data is submitted.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(
                        error.getField(),
                        error.getDefaultMessage()));

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", 400);
        response.put("error", "Bad Request");
        response.put("message", "Vehicle validation failed");
        response.put("errors", errors);

        return ResponseEntity.badRequest().body(response);
    }
}