/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: VehicleModelYearException.java
 * Author: Brian Lawt
 * Date: December 13, 2026
 *
 * Purpose:
 * Represents a violation of the vehicle model year
 * business validation rule.
 */

package ca.hccis.squash.rest;

/**
 * Exception thrown when a vehicle violates the model year
 * business validation rule.
 *
 * @author Brian Lawt
 * @since 2026-12-13
 */
public class VehicleModelYearException extends RuntimeException {

    /**
     * Constructs an exception with a validation message.
     *
     * @param message Description of the validation error
     */
    public VehicleModelYearException(String message) {
        super(message);
    }
}