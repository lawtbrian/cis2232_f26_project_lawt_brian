/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 4 - Web Service API
 * File: VehicleGraphQLController.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Provides GraphQL queries and mutations for retrieving
 * and creating vehicle records using Spring Data JPA.
 * Reuses existing vehicle validation and calculations.
 */

package ca.hccis.squash.graphql;

import ca.hccis.squash.jpa.entity.Vehicle;
import ca.hccis.squash.repositories.VehicleRepository;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class VehicleGraphQLController {

    private final VehicleRepository repo;
    private final Validator validator;

    public VehicleGraphQLController(
            VehicleRepository repo,
            Validator validator) {

        this.repo = repo;
        this.validator = validator;
    }

    /**
     * Retrieves all vehicles from the database.
     */
    @QueryMapping
    public List<Vehicle> vehicles() {

        return repo.findAll();
    }

    /**
     * Retrieves an individual vehicle by ID.
     */
    @QueryMapping
    public Vehicle vehicleById(@Argument("id") Integer id) {

        return repo.findById(id).orElse(null);
    }

    /**
     * Validates and creates a new vehicle.
     */
    @MutationMapping
    public Vehicle createVehicle(
            @Argument("input") Vehicle vehicle) {

        vehicle.setVehicleId(null);

        if (vehicle.getAccidentClaimAmount() == null) {
            vehicle.setAccidentClaimAmount(0.0);
        }

        Set<ConstraintViolation<Vehicle>> violations =
                validator.validate(vehicle);

        if (!violations.isEmpty()) {

            String errors = violations.stream()
                    .map(violation -> violation.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));

            throw new IllegalArgumentException(errors);
        }

        return repo.save(vehicle);
    }

    /**
     * Converts invalid vehicle input into a readable
     * GraphQL error response.
     */
    @GraphQlExceptionHandler
    public GraphQLError handleValidationError(
            IllegalArgumentException exception,
            DataFetchingEnvironment environment) {

        return GraphqlErrorBuilder.newError(environment)
                .errorType(ErrorType.BAD_REQUEST)
                .message(exception.getMessage())
                .build();
    }
}