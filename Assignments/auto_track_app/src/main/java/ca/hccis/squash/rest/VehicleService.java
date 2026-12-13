/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: VehicleService.java
 * Author: Brian Lawt
 * Date: December 13, 2026
 *
 * Purpose:
 * Provides REST API services for retrieving, creating,
 * updating and deleting vehicle records.
 * Uses Spring Data JPA, Jakarta Validation and custom
 * business validation rules.
 */

package ca.hccis.squash.rest;

import ca.hccis.squash.bo.VehicleValidationBO;
import ca.hccis.squash.jpa.entity.Vehicle;
import ca.hccis.squash.repositories.VehicleRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;


/**
 * REST controller responsible for managing vehicle records
 * and enforcing vehicle business validation rules.
 *
 * @author Brian Lawt
 * @since 2026-12-03
 */
@RestController
@RequestMapping("/api/VehicleService/v1/vehicles")
@Tag(name = "Vehicle Service",
    description = "Auto Track vehicle management REST API")


public class VehicleService {

    private final VehicleRepository repo;

    public VehicleService(VehicleRepository repo) {
        this.repo = repo;
    }

    /**
     * Retrieves all vehicles.
     *
     *  @return HTTP 200 with a list of vehicles
     */
    @Operation(summary = "Retrieve all vehicles",
            description = "Returns all vehicle records and calculated costs.")
    @ApiResponse(responseCode = "200",
            description = "Vehicles retrieved successfully")
    @GetMapping
    public ResponseEntity<List<Vehicle>> getAll() {

        List<Vehicle> vehicles = repo.findAll();

        return ResponseEntity.ok(vehicles);
    }

    /**
     * Retrieves a single vehicle by its ID.
     *
     * @param id Unique identifier of the vehicle
     * @return HTTP 200 if found or HTTP 404 if not found
     */
    @Operation(summary = "Retrieve a vehicle by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Vehicle found"),
            @ApiResponse(responseCode = "404",
                    description = "Vehicle not found",
                    content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Vehicle> getById(
            @PathVariable Integer id) {

        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Validates and creates a new vehicle.
     *
     * @param vehicle Vehicle containing the submitted information
     * @return HTTP 201 with the created vehicle
     * @throws VehicleModelYearException If the model year violates
     *         the business validation rule
     */
    @Operation(summary = "Add a new vehicle")
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                    description = "Vehicle created successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid vehicle data")
    })
    @PostMapping
    public ResponseEntity<Vehicle> create(
            @Valid @RequestBody Vehicle vehicle) {

        // Ensure a new record is created.
        vehicle.setVehicleId(null);

        // Apply custom business validation
        validateBusinessRules(vehicle);

        if (vehicle.getAccidentClaimAmount() == null) {
            vehicle.setAccidentClaimAmount(0.0);
        }

        Vehicle savedVehicle = repo.save(vehicle);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(savedVehicle.getVehicleId())
                .toUri();

        return ResponseEntity.created(location)
                .body(savedVehicle);
    }

    /**
     * Validates and updates an existing vehicle.
     *
     * @param id Unique identifier of the vehicle
     * @param vehicle Vehicle containing the updated information
     * @return HTTP 200 if updated or HTTP 404 if not found
     * @throws VehicleModelYearException If the model year violates
     *         the business validation rule
     */
    @Operation(summary = "Update an existing vehicle")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Vehicle updated successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid vehicle data"),
            @ApiResponse(responseCode = "404",
                    description = "Vehicle not found",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Vehicle> update(
            @PathVariable Integer id,
            @Valid @RequestBody Vehicle vehicle) {

        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        vehicle.setVehicleId(id);

        // Apply custom business validation.
        validateBusinessRules(vehicle);

        if (vehicle.getAccidentClaimAmount() == null) {
            vehicle.setAccidentClaimAmount(0.0);
        }

        Vehicle savedVehicle = repo.save(vehicle);

        return ResponseEntity.ok(savedVehicle);
    }

    /**
     * Deletes an existing vehicle by its ID.
     *
     * @param id Unique identifier of the vehicle
     * @return HTTP 204 if deleted or HTTP 404 if not found
     */
    @Operation(summary = "Delete a vehicle")
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                    description = "Vehicle deleted successfully",
                    content = @Content),
            @ApiResponse(responseCode = "404",
                    description = "Vehicle not found",
                    content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id) {

        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repo.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    /**
     * Validates the vehicle model year against the business rule.
     *
     * @param vehicle Vehicle being validated
     * @throws VehicleModelYearException If the model year is invalid
     */
    private void validateBusinessRules(Vehicle vehicle) {

        String yearError = VehicleValidationBO
                .validateModelYear(vehicle.getYear());

        if (yearError != null) {
            throw new VehicleModelYearException(yearError);
        }
    }
}