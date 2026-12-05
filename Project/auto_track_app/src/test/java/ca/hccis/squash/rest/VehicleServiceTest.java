/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 4 - Web Service API
 * File: VehicleServiceTest.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Tests REST API endpoints, HTTP response codes,
 * JSON responses and vehicle validation using
 * JUnit, Mockito and MockMvc.
 */

package ca.hccis.squash.rest;

import ca.hccis.squash.jpa.entity.Vehicle;
import ca.hccis.squash.repositories.VehicleRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    private static final String BASE_URL =
            "/api/VehicleService/v1/vehicles";

    @Mock
    private VehicleRepository repo;

    private MockMvc mockMvc;

    private Vehicle vehicle;

    private static final String VALID_JSON = """
            {
                "make": "Toyota",
                "model": "Corolla",
                "year": 2020,
                "mileage": 85000,
                "askingPrice": 12500,
                "marketValue": 15000,
                "accidentClaimAmount": 0,
                "estimatedRepairs": 800,
                "ownershipCount": 2,
                "inspectionStatus": true,
                "otherCosts": 500
            }
            """;

    private static final String INVALID_JSON = """
            {
                "make": "",
                "model": "",
                "year": 2020,
                "mileage": 85000,
                "askingPrice": -12500,
                "marketValue": 15000,
                "accidentClaimAmount": 0,
                "estimatedRepairs": 800,
                "ownershipCount": 2,
                "inspectionStatus": true,
                "otherCosts": 500
            }
            """;

    /**
     * Prepares an isolated REST controller and test vehicle
     * before each unit test.
     */
    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(new VehicleService(repo))
                .setControllerAdvice(
                        new VehicleApiExceptionHandler())
                .build();

        vehicle = new Vehicle();

        vehicle.setVehicleId(1);
        vehicle.setMake("Toyota");
        vehicle.setModel("Corolla");
        vehicle.setYear(2020);
        vehicle.setMileage(85000.0);
        vehicle.setAskingPrice(12500.0);
        vehicle.setMarketValue(15000.0);
        vehicle.setAccidentClaimAmount(0.0);
        vehicle.setEstimatedRepairs(800.0);
        vehicle.setOwnershipCount(2);
        vehicle.setInspectionStatus(true);
        vehicle.setOtherCosts(500.0);
    }

    /**
     * Test 1: GET all vehicles returns HTTP 200.
     */
    @Test
    void getAllVehiclesReturns200() throws Exception {

        when(repo.findAll()).thenReturn(List.of(vehicle));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].make").value("Toyota"))
                .andExpect(jsonPath("$[0].model").value("Corolla"));

        verify(repo).findAll();
    }

    /**
     * Test 2: GET an existing vehicle returns HTTP 200
     * and the correct vehicle details.
     */
    @Test
    void getExistingVehicleReturns200() throws Exception {

        when(repo.findById(1))
                .thenReturn(Optional.of(vehicle));

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleId").value(1))
                .andExpect(jsonPath("$.make").value("Toyota"))
                .andExpect(jsonPath("$.totalEstimatedCost")
                        .value(13800.0))
                .andExpect(jsonPath("$.potentialDifference")
                        .value(1200.0));

        verify(repo).findById(1);
    }

    /**
     * Test 3: GET a nonexistent vehicle returns HTTP 404.
     */
    @Test
    void getMissingVehicleReturns404() throws Exception {

        when(repo.findById(999))
                .thenReturn(Optional.empty());

        mockMvc.perform(get(BASE_URL + "/999"))
                .andExpect(status().isNotFound());

        verify(repo).findById(999);
    }

    /**
     * Test 4: POST valid vehicle data returns HTTP 201.
     */
    @Test
    void createValidVehicleReturns201() throws Exception {

        when(repo.save(any(Vehicle.class)))
                .thenAnswer(invocation -> {

                    Vehicle saved = invocation.getArgument(0);
                    saved.setVehicleId(4);

                    return saved;
                });

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location", endsWith(BASE_URL + "/4")))
                .andExpect(jsonPath("$.vehicleId").value(4))
                .andExpect(jsonPath("$.make").value("Toyota"))
                .andExpect(jsonPath("$.totalEstimatedCost")
                        .value(13800.0));

        verify(repo).save(any(Vehicle.class));
    }

    /**
     * Test 5: POST invalid vehicle data returns HTTP 400.
     * Invalid records must not be saved.
     */
    @Test
    void createInvalidVehicleReturns400() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INVALID_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.make").exists())
                .andExpect(jsonPath("$.errors.model").exists())
                .andExpect(jsonPath("$.errors.askingPrice").exists());

        verify(repo, never()).save(any(Vehicle.class));
    }

    /**
     * Test 6: PUT an existing vehicle returns HTTP 200.
     */
    @Test
    void updateExistingVehicleReturns200() throws Exception {

        when(repo.existsById(1)).thenReturn(true);

        when(repo.save(any(Vehicle.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        String updatedJson = VALID_JSON.replace(
                "\"askingPrice\": 12500",
                "\"askingPrice\": 14000");

        mockMvc.perform(put(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleId").value(1))
                .andExpect(jsonPath("$.askingPrice").value(14000.0))
                .andExpect(jsonPath("$.totalEstimatedCost")
                        .value(15300.0))
                .andExpect(jsonPath("$.potentialDifference")
                        .value(-300.0));

        verify(repo).save(any(Vehicle.class));
    }

    /**
     * Test 7: PUT a nonexistent vehicle returns HTTP 404.
     */
    @Test
    void updateMissingVehicleReturns404() throws Exception {

        when(repo.existsById(999)).thenReturn(false);

        mockMvc.perform(put(BASE_URL + "/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isNotFound());

        verify(repo, never()).save(any(Vehicle.class));
    }

    /**
     * Test 8: DELETE an existing vehicle returns HTTP 204.
     */
    @Test
    void deleteExistingVehicleReturns204() throws Exception {

        when(repo.existsById(1)).thenReturn(true);

        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(repo).deleteById(1);
    }

    /**
     * Test 9: DELETE a nonexistent vehicle returns HTTP 404.
     */
    @Test
    void deleteMissingVehicleReturns404() throws Exception {

        when(repo.existsById(999)).thenReturn(false);

        mockMvc.perform(delete(BASE_URL + "/999"))
                .andExpect(status().isNotFound());

        verify(repo, never()).deleteById(anyInt());
    }
}