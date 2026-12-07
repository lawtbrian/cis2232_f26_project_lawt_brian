
package ca.hccis.squash.controllers;

import ca.hccis.squash.entity.VehicleRecallResponse;
import ca.hccis.squash.service.VehicleRecallService;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ca.hccis.squash.util.CisUtilityNetwork.ApiResponseException;

import java.time.Year;

/**
 * Handles vehicle recall searches using the external NHTSA API.
 * Validates user input and passes recall results to the MVC view.
 *
 * @author Brian Lawt
 * @since 20261207
 * Course: CIS-2232
 * Assignment 4 - External API Integration
 */
@Controller
@RequestMapping("/recalls")
public class VehicleRecallController {

    private static final Logger logger =
            LoggerFactory.getLogger(VehicleRecallController.class);

    private final VehicleRecallService vehicleRecallService;

    public VehicleRecallController(
            VehicleRecallService vehicleRecallService) {

        this.vehicleRecallService = vehicleRecallService;
    }

    /**
     * Displays the vehicle recall search page.
     *
     * @param model MVC model
     * @return Vehicle recall search view
     */
    @GetMapping
    public String home(Model model) {

        model.addAttribute("make", "");
        model.addAttribute("vehicleModel", "");
        model.addAttribute("year", "");

        return "recalls/search";
    }

    /**
     * Validates the search criteria and retrieves vehicle
     * recall information from the NHTSA API.
     *
     * @param make Vehicle manufacturer
     * @param vehicleModel Vehicle model
     * @param year Vehicle model year
     * @param model MVC model
     * @return Vehicle recall results view
     */
    @GetMapping("/search")
    public String searchRecalls(
            @RequestParam(name = "make", defaultValue = "") String make,
            @RequestParam(name = "vehicleModel", defaultValue = "") String vehicleModel,
            @RequestParam(name = "year", defaultValue = "") String year,
            Model model) {

        // Remove unnecessary spaces
        make = make.trim();
        vehicleModel = vehicleModel.trim();
        year = year.trim();

        // Preserve the user's search criteria
        model.addAttribute("make", make);
        model.addAttribute("vehicleModel", vehicleModel);
        model.addAttribute("year", year);

        // Validate required fields
        if (make.isBlank() || vehicleModel.isBlank()
                || year.isBlank()) {

            model.addAttribute("error",
                    "Make, model and year are required.");

            return "recalls/search";
        }

        // Validate the year
        if (!year.matches("[0-9]{4}")) {

            model.addAttribute("error",
                    "Please enter a valid four-digit year.");

            return "recalls/search";
        }

        int modelYear = Integer.parseInt(year);
        int maximumYear = Year.now().getValue() + 1;

        if (modelYear < 1886 || modelYear > maximumYear) {

            model.addAttribute("error",
                    "Please enter a year between 1886 and "
                            + maximumYear + ".");

            return "recalls/search";
        }

        try {

            // Retrieve and process the external API response
            VehicleRecallResponse response =
                    vehicleRecallService.getRecalls(
                            make, vehicleModel, modelYear);

            // Pass the results to the HTML view
            model.addAttribute("response", response);

            // Handle searches with no recall records
            if (response.getResults().isEmpty()) {

                model.addAttribute("message",
                        "No recalls were found for this vehicle.");
            }

        } catch (ApiResponseException e) {

            // Handle specific HTTP response codes
            logger.error("NHTSA API returned HTTP " + e.getStatusCode());

            if (e.getStatusCode() == 400) {

                model.addAttribute("error",
                        "Invalid vehicle information. "
                                + "Please check the make, model and year.");

            } else {

                model.addAttribute("error",
                        "Unable to retrieve vehicle recall information. "
                                + "Please try again later.");
            }

        } catch (IllegalStateException | JSONException e) {

            // Handle connection failures and invalid JSON responses
            logger.error("Error retrieving vehicle recalls", e);

            model.addAttribute("error",
                    "Unable to retrieve vehicle recall information. "
                            + "Please try again later.");
        }


        return "recalls/search";
    }
}
