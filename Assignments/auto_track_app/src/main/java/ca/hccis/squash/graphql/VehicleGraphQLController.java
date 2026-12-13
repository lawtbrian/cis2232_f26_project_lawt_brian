/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: VehicleGraphQLController.java
 * Author: Brian Lawt
 * Date: December 13, 2026
 *
 * Purpose:
 * Provides GraphQL queries and mutations for retrieving
 * and creating vehicle records using Spring Data JPA.
 * Enforces Jakarta validation and custom business rules
 * while reusing existing vehicle calculations.
 */

package ca.hccis.squash.graphql;

import ca.hccis.squash.bo.VehicleValidationBO;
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

/**
 * GraphQL controller responsible for retrieving and creating
 * vehicle records while enforcing validation and business rules.
 *
 * @author Brian Lawt
 * @since 2026-12-03
 */
@Controller
public class VehicleGraphQLController {

    private final VehicleRepository repo;
    private final Validator validator;

    /**
     * Constructs the vehicle GraphQL controller.
     *
     * @param repo Repository used to access vehicle records
     * @param validator Validator used to check vehicle information
     */
    public VehicleGraphQLController(
            VehicleRepository repo,
            Validator validator) {

        this.repo = repo;
        this.validator = validator;
    }

    /**
     * Retrieves all vehicles from the database.
     *
     * @return A list of all vehicle records
     */
    @QueryMapping
    public List<Vehicle> vehicles() {

        return repo.findAll();
    }

    /**
     * Retrieves an individual vehicle by ID.
     *
     * @param id Unique identifier of the vehicle
     * @return The matching vehicle or null if not found
     */
    @QueryMapping
    public Vehicle vehicleById(@Argument("id") Integer id) {

        return repo.findById(id).orElse(null);
    }

    /**
     * Validates and creates a new vehicle using Jakarta
     * validation and custom business validation.
     *
     * @param vehicle Vehicle containing the submitted information
     * @return The newly saved vehicle
     * @throws IllegalArgumentException If the vehicle information
     *         violates standard validation or a business rule
     */
    @MutationMapping
    public Vehicle createVehicle(
            @Argument("input") Vehicle vehicle) {

        vehicle.setVehicleId(null);

        if (vehicle.getAccidentClaimAmount() == null) {
            vehicle.setAccidentClaimAmount(0.0);
        }

        // Apply standard Jakarta validation.
        Set<ConstraintViolation<Vehicle>> violations =
                validator.validate(vehicle);

        if (!violations.isEmpty()) {

            String errors = violations.stream()
                    .map(violation -> violation.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));

            throw new IllegalArgumentException(errors);
        }

        // Apply custom business validation.
        String yearError = VehicleValidationBO
                .validateModelYear(vehicle.getYear());

        if (yearError != null) {
            throw new IllegalArgumentException(yearError);
        }

        return repo.save(vehicle);
    }

    /**
     * Converts invalid vehicle input into a readable
     * GraphQL error response.
     *
     * @param exception Exception containing the validation message
     * @param environment Current GraphQL data fetching environment
     * @return A GraphQL error containing the validation message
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