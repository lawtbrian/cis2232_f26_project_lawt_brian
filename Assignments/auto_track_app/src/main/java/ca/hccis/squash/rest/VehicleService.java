/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 4 - Web Service API
 * File: VehicleService.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Provides REST API services for retrieving, creating,
 * updating and deleting vehicle records.
 * Uses Spring Data JPA and Jakarta Validation.
 */

package ca.hccis.squash.rest;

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
     * Returns HTTP 400 if the submitted data is invalid.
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

        if (vehicle.getAccidentClaimAmount() == null) {
            vehicle.setAccidentClaimAmount(0.0);
        }

        Vehicle savedVehicle = repo.save(vehicle);

        return ResponseEntity.ok(savedVehicle);
    }

    /**
     * Deletes an existing vehicle by its ID.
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
}