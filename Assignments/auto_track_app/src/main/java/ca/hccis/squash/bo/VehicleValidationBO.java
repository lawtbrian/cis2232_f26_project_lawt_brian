/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: VehicleValidationBO.java
 * Author: Brian Lawt
 * Date: December 12, 2026
 *
 * Purpose:
 * Provides custom business validation for vehicle records
 * beyond standard Spring validation.
 */

package ca.hccis.squash.bo;

import java.time.Year;

/**
 * Provides business rules for validating vehicle information.
 *
 * @author Brian Lawt
 * @since 2026-12-12
 */
public class VehicleValidationBO {

    /**
     * Validates that a vehicle's model year is no more than
     * one year ahead of the current calendar year.
     *
     * @param year The vehicle model year
     * @return An error message if the year is invalid,
     *         or null if no business rule is violated
     */
    public static String validateModelYear(Integer year) {

        int maximumYear = Year.now().getValue() + 1;

        if (year != null && year > maximumYear) {

            return "Vehicle model year cannot be later than "
                    + maximumYear + ".";
        }

        return null;
    }
}