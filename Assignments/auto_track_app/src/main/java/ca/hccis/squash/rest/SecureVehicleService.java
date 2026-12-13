/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: SecureVehicleService.java
 * Author: Brian Lawt
 * Date: December 13, 2026
 *
 * Purpose:
 * Provides a secured REST service for retrieving
 * all vehicles using OAuth 2.0 JWT authentication.
 * Documents the secured endpoint using Swagger.
 *
 * Originally developed for Sprint 4 - Web Service API.
 */

package ca.hccis.squash.rest;

import ca.hccis.squash.jpa.entity.Vehicle;
import ca.hccis.squash.repositories.VehicleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller responsible for providing authenticated
 * access to vehicle records using OAuth 2.0 JWT authentication.
 * Documents the secured endpoint and its expected HTTP
 * response codes using Swagger annotations.
 *
 * @author Brian Lawt
 * @since 2026-12-03
 */
@RestController
@RequestMapping("/apisecure/v1/vehicles")
@Tag(
        name = "Secure Vehicle Service",
        description = "OAuth 2.0 secured vehicle REST API"
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
public class SecureVehicleService {

    private final VehicleRepository vehicleRepository;

    /**
     * Constructs the secured vehicle REST controller
     * with its repository.
     *
     * @param vehicleRepository Repository used to access vehicle records
     */
    public SecureVehicleService(
            VehicleRepository vehicleRepository) {

        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Retrieves all vehicles for an authorized request.
     * JWT authentication and access control are handled
     * by the Spring Security configuration.
     *
     * @return HTTP 200 response containing the list of vehicles
     */
    @Operation(
            summary = "Retrieve all vehicles securely",
            description = "Requires a valid JWT bearer token."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Vehicles retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT token",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied",
                    content = @Content
            )
    })
    @GetMapping
    public ResponseEntity<List<Vehicle>> getAllSecure() {

        return ResponseEntity.ok(vehicleRepository.findAll());
    }
}