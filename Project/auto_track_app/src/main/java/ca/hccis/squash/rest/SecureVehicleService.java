/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 4 - Web Service API
 * File: SecureVehicleService.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Provides a secured REST service for retrieving
 * all vehicles using OAuth 2.0 JWT authentication.
 */

package ca.hccis.squash.rest;

import ca.hccis.squash.jpa.entity.Vehicle;
import ca.hccis.squash.repositories.VehicleRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/apisecure/v1/vehicles")
@Tag(name = "Secure Vehicle Service",
        description = "OAuth 2.0 secured vehicle REST API")
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
public class SecureVehicleService {

    private final VehicleRepository repo;

    public SecureVehicleService(VehicleRepository repo) {
        this.repo = repo;
    }

    /**
     * Retrieves all vehicles when the request contains
     * a valid JWT authentication token.
     */
    @Operation(summary = "Retrieve all vehicles securely",
            description = "Requires a valid JWT bearer token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Vehicles retrieved successfully"),
            @ApiResponse(responseCode = "401",
                    description = "Missing or invalid JWT token",
                    content = @Content),
            @ApiResponse(responseCode = "403",
                    description = "Access denied",
                    content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<Vehicle>> getAllSecure() {

        return ResponseEntity.ok(repo.findAll());
    }
}