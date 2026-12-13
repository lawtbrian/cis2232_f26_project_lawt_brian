/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: VehicleRepository.java
 * Author: Brian Lawt
 * Date: December 12, 2026
 *
 * Purpose:
 * Provides database access for vehicle records using
 * Spring Data JPA. Supports listing, adding, updating,
 * deleting, and searching vehicles by make or model
 * without manually writing SQL.
 */

package ca.hccis.squash.repositories;

import ca.hccis.squash.jpa.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing vehicle records.
 *
 * @author Brian Lawt
 * @since 2026-11-18
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Integer> {

    /**
     * Searches for vehicles by make or model using
     * case-insensitive partial matching.
     *
     * @param make The vehicle make to search for
     * @param model The vehicle model to search for
     * @return A list of matching vehicles
     */
    List<Vehicle> findByMakeContainingIgnoreCaseOrModelContainingIgnoreCase(
            String make, String model);
}