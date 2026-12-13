/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: VehicleApiExceptionHandler.java
 * Author: Brian Lawt
 * Date: December 13, 2026
 *
 * Purpose:
 * Handles REST API validation and custom business validation
 * errors. Returns readable JSON responses with appropriate
 * HTTP status codes.
 */

package ca.hccis.squash.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles standard and custom business validation errors
 * for the vehicle REST API.
 *
 * @author Brian Lawt
 * @since 2026-12-03
 */
@RestControllerAdvice(assignableTypes = VehicleService.class)
public class VehicleApiExceptionHandler {

    /**
     * Returns HTTP 400 and field-specific validation messages
     * when invalid vehicle data is submitted.
     *
     * @param exception The Spring validation exception
     * @return A JSON response containing field validation errors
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

    /**
     * Returns HTTP 400 when the vehicle model year
     * violates a business validation rule.
     *
     * @param exception The business validation exception
     * @return A JSON response containing the validation error
     */
    @ExceptionHandler(VehicleModelYearException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessValidation(
            VehicleModelYearException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        errors.put("year", exception.getMessage());

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", 400);
        response.put("error", "Bad Request");
        response.put("message", "Vehicle validation failed");
        response.put("errors", errors);

        return ResponseEntity.badRequest().body(response);
    }
}