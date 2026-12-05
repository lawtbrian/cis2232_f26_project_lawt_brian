/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 4 - Web Service API
 * File: VehicleBOTest.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Unit tests for vehicle cost calculations and
 * potential differences using JUnit.
 */

package ca.hccis.squash.bo;

import ca.hccis.squash.jpa.entity.Vehicle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VehicleBOTest {

    /**
     * Tests the total estimated cost calculation.
     */
    @Test
    void calculateTotalEstimatedCost() {

        Vehicle vehicle = new Vehicle();

        vehicle.setAskingPrice(10000.0);
        vehicle.setEstimatedRepairs(2000.0);
        vehicle.setOtherCosts(500.0);

        double expected = 12500.0;
        double actual = vehicle.getTotalEstimatedCost();

        assertEquals(expected, actual, 0.001);
    }

    /**
     * Tests a positive potential difference.
     */
    @Test
    void calculatePositivePotentialDifference() {

        Vehicle vehicle = new Vehicle();

        vehicle.setAskingPrice(10000.0);
        vehicle.setEstimatedRepairs(2000.0);
        vehicle.setOtherCosts(500.0);
        vehicle.setMarketValue(15000.0);

        double expected = 2500.0;
        double actual = vehicle.getPotentialDifference();

        assertEquals(expected, actual, 0.001);
    }

    /**
     * Tests a negative potential difference.
     */
    @Test
    void calculateNegativePotentialDifference() {

        Vehicle vehicle = new Vehicle();

        vehicle.setAskingPrice(12000.0);
        vehicle.setEstimatedRepairs(3000.0);
        vehicle.setOtherCosts(1000.0);
        vehicle.setMarketValue(15000.0);

        double expected = -1000.0;
        double actual = vehicle.getPotentialDifference();

        assertEquals(expected, actual, 0.001);
    }
}