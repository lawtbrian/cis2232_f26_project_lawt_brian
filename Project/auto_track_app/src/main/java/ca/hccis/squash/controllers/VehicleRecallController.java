/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: VehicleRecallController.java
 * Author: Brian Lawt
 * Date: December 13, 2026
 *
 * Purpose:
 * Handles vehicle recall searches using the external
 * NHTSA API. Validates search criteria, retrieves recall
 * information, and handles API communication errors.
 *
 * Originally developed for Assignment 4 -
 * External API Integration.
 */

package ca.hccis.squash.controllers;

import ca.hccis.squash.entity.VehicleRecallResponse;
import ca.hccis.squash.service.VehicleRecallService;
import ca.hccis.squash.util.CisUtilityNetwork.ApiResponseException;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Year;

/**
 * Controller responsible for retrieving vehicle recall
 * information using the external NHTSA API.
 * Validates user input, handles API errors, and passes
 * recall results to the MVC view.
 *
 * @author Brian Lawt
 * @since 2026-12-07
 */
@Controller
@RequestMapping("/recalls")
public class VehicleRecallController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(VehicleRecallController.class);

    private static final int MINIMUM_YEAR = 1886;

    private static final String RECALL_SEARCH_VIEW =
            "recalls/search";

    private static final String API_ERROR_MESSAGE =
            "Unable to retrieve vehicle recall information. "
                    + "Please try again later.";

    private final VehicleRecallService vehicleRecallService;

    /**
     * Constructs the vehicle recall controller with its service.
     *
     * @param vehicleRecallService Service used to retrieve
     *                             vehicle recall information
     */
    public VehicleRecallController(
            VehicleRecallService vehicleRecallService) {

        this.vehicleRecallService = vehicleRecallService;
    }

    /**
     * Displays the vehicle recall search page with empty
     * search criteria.
     *
     * @param model Model used to pass search criteria to the view
     * @return The vehicle recall search template
     */
    @GetMapping
    public String home(Model model) {

        model.addAttribute("make", "");
        model.addAttribute("vehicleModel", "");
        model.addAttribute("year", "");

        return RECALL_SEARCH_VIEW;
    }

    /**
     * Validates the search criteria and retrieves vehicle
     * recall information from the NHTSA API.
     * Handles invalid input, empty results, and API errors.
     *
     * @param make Vehicle manufacturer
     * @param vehicleModel Vehicle model
     * @param year Vehicle model year
     * @param model Model used to pass recall information to the view
     * @return The vehicle recall search template
     */
    @GetMapping("/search")
    public String searchRecalls(
            @RequestParam(name = "make", defaultValue = "")
            String make,
            @RequestParam(name = "vehicleModel", defaultValue = "")
            String vehicleModel,
            @RequestParam(name = "year", defaultValue = "")
            String year,
            Model model) {

        // Remove unnecessary spaces.
        make = make.trim();
        vehicleModel = vehicleModel.trim();
        year = year.trim();

        // Preserve the user's search criteria.
        model.addAttribute("make", make);
        model.addAttribute("vehicleModel", vehicleModel);
        model.addAttribute("year", year);

        // Validate required fields.
        if (make.isBlank() || vehicleModel.isBlank()
                || year.isBlank()) {

            model.addAttribute(
                    "error",
                    "Make, model and year are required.");

            return RECALL_SEARCH_VIEW;
        }

        // Validate that the year contains four digits.
        if (!year.matches("[0-9]{4}")) {

            model.addAttribute(
                    "error",
                    "Please enter a valid four-digit year.");

            return RECALL_SEARCH_VIEW;
        }

        int modelYear = Integer.parseInt(year);
        int maximumYear = Year.now().getValue() + 1;

        // Validate the permitted vehicle model year range.
        if (modelYear < MINIMUM_YEAR
                || modelYear > maximumYear) {

            model.addAttribute(
                    "error",
                    "Please enter a year between "
                            + MINIMUM_YEAR + " and "
                            + maximumYear + ".");

            return RECALL_SEARCH_VIEW;
        }

        try {

            // Retrieve recall information from the external API.
            VehicleRecallResponse response =
                    vehicleRecallService.getRecalls(
                            make, vehicleModel, modelYear);

            // Pass the results to the HTML view.
            model.addAttribute("response", response);

            // Handle searches with no recall records.
            if (response.getResults().isEmpty()) {

                model.addAttribute(
                        "message",
                        "No recalls were found for this vehicle.");
            }

        } catch (ApiResponseException e) {

            // Handle unsuccessful HTTP response codes.
            LOGGER.error(
                    "NHTSA API returned HTTP {}",
                    e.getStatusCode());

            if (e.getStatusCode() == 400) {

                model.addAttribute(
                        "error",
                        "Invalid vehicle information. "
                                + "Please check the make, model and year.");

            } else {

                model.addAttribute(
                        "error",
                        API_ERROR_MESSAGE);
            }

        } catch (IllegalStateException | JSONException e) {

            // Handle connection failures and invalid JSON responses.
            LOGGER.error(
                    "Error retrieving vehicle recalls.", e);

            model.addAttribute(
                    "error",
                    API_ERROR_MESSAGE);
        }

        return RECALL_SEARCH_VIEW;
    }
}