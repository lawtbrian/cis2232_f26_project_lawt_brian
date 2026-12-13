/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: VehicleController.java
 * Author: Brian Lawt
 * Date: December 13, 2026
 *
 * Purpose:
 * Handles vehicle CRUD and search operations using Spring MVC
 * and Spring Data JPA. Enforces custom business validation
 * and displays vehicle details and calculation results.
 */

package ca.hccis.squash.controllers;

import ca.hccis.squash.bo.VehicleValidationBO;
import ca.hccis.squash.jpa.entity.Vehicle;
import ca.hccis.squash.repositories.VehicleRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller responsible for managing vehicle records,
 * searching vehicles, enforcing business validation,
 * and displaying business calculations.
 *
 * @author Brian Lawt
 * @since 2026-11-18
 */
@Controller
public class VehicleController {

    private final VehicleRepository vehicleRepository;

    /**
     * Constructs the vehicle controller with its repository.
     *
     * @param vehicleRepository Repository used to access vehicle records
     */
    public VehicleController(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Retrieves all vehicles or searches for vehicles by make or model.
     * Searching supports case-insensitive partial matching.
     *
     * @param keyword Optional search keyword
     * @param model Model used to pass vehicle records to the view
     * @return The vehicle list template
     */
    @GetMapping("/vehicles")
    public String listVehicles(
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model) {

        if (keyword == null || keyword.isBlank()) {

            model.addAttribute("vehicles",
                    vehicleRepository.findAll());

            keyword = "";

        } else {

            keyword = keyword.trim();

            model.addAttribute("vehicles",
                    vehicleRepository
                            .findByMakeContainingIgnoreCaseOrModelContainingIgnoreCase(
                                    keyword, keyword));
        }

        model.addAttribute("keyword", keyword);

        return "vehicles/list";
    }

    /**
     * Displays the form for adding a new vehicle.
     *
     * @param model Model used to pass a new vehicle to the view
     * @return The vehicle form template
     */
    @GetMapping("/vehicles/add")
    public String showAddForm(Model model) {

        model.addAttribute("vehicle", new Vehicle());

        return "vehicles/form";
    }

    /**
     * Validates and saves a new vehicle.
     * Redirects to the vehicle calculation results.
     *
     * @param vehicle Vehicle containing the submitted information
     * @param bindingResult Results of vehicle validation
     * @param redirectAttributes Attributes used to display a success message
     * @return The vehicle form or a redirect to the vehicle details page
     */
    @PostMapping("/vehicles/add")
    public String addVehicle(
            @Valid @ModelAttribute("vehicle") Vehicle vehicle,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        // Ensure a new vehicle record is created.
        vehicle.setVehicleId(null);

        return saveVehicle(
                vehicle,
                bindingResult,
                redirectAttributes,
                "Vehicle added successfully.");
    }

    /**
     * Displays the edit form for an existing vehicle.
     *
     * @param id Unique identifier of the vehicle
     * @param model Model used to pass the vehicle to the view
     * @return The vehicle form template
     * @throws ResponseStatusException If the vehicle is not found
     */
    @GetMapping("/vehicles/edit/{id}")
    public String showEditForm(
            @PathVariable Integer id, Model model) {

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vehicle not found"));

        model.addAttribute("vehicle", vehicle);

        return "vehicles/form";
    }

    /**
     * Validates and updates an existing vehicle.
     * Redirects to the updated calculation results.
     *
     * @param id Unique identifier of the vehicle
     * @param vehicle Vehicle containing the updated information
     * @param bindingResult Results of vehicle validation
     * @param redirectAttributes Attributes used to display a success message
     * @return The vehicle form or a redirect to the vehicle details page
     * @throws ResponseStatusException If the vehicle is not found
     */
    @PostMapping("/vehicles/edit/{id}")
    public String updateVehicle(
            @PathVariable Integer id,
            @Valid @ModelAttribute("vehicle") Vehicle vehicle,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (!vehicleRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Vehicle not found");
        }

        vehicle.setVehicleId(id);

        return saveVehicle(
                vehicle,
                bindingResult,
                redirectAttributes,
                "Vehicle updated successfully.");
    }

    /**
     * Displays a saved vehicle and its business calculation results.
     * Uses the calculation methods defined in the Vehicle entity.
     *
     * @param id Unique identifier of the vehicle
     * @param model Model used to pass vehicle information and calculations
     * @return The vehicle details template
     * @throws ResponseStatusException If the vehicle is not found
     */
    @GetMapping("/vehicles/details/{id}")
    public String showVehicleDetails(
            @PathVariable Integer id, Model model) {

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vehicle not found"));

        model.addAttribute("vehicle", vehicle);

        model.addAttribute("totalEstimatedCost",
                vehicle.getTotalEstimatedCost());

        model.addAttribute("potentialDifference",
                vehicle.getPotentialDifference());

        return "vehicles/details";
    }

    /**
     * Deletes an existing vehicle using Spring Data JPA.
     * Uses POST because the operation modifies the database.
     *
     * @param id Unique identifier of the vehicle to delete
     * @return A redirect to the vehicle list page
     * @throws ResponseStatusException If the vehicle is not found
     */
    @PostMapping("/vehicles/delete/{id}")
    public String deleteVehicle(@PathVariable Integer id) {

        if (!vehicleRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Vehicle not found");
        }

        vehicleRepository.deleteById(id);

        return "redirect:/vehicles";
    }

    /**
     * Applies business validation and saves a valid vehicle.
     * Provides shared saving functionality for adding and
     * updating vehicle records.
     *
     * @param vehicle Vehicle to validate and save
     * @param bindingResult Results of vehicle validation
     * @param redirectAttributes Attributes used to display a success message
     * @param successMessage Message displayed after saving
     * @return The vehicle form if validation fails, otherwise
     *         a redirect to the vehicle details page
     */
    private String saveVehicle(
            Vehicle vehicle,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            String successMessage) {

        // Apply custom business validation.
        String yearError = VehicleValidationBO
                .validateModelYear(vehicle.getYear());

        if (yearError != null) {
            bindingResult.rejectValue("year", "business.year", yearError);
        }

        // Prevent invalid vehicle information from being saved.
        if (bindingResult.hasErrors()) {
            return "vehicles/form";
        }

        // Default an optional accident claim amount to zero.
        if (vehicle.getAccidentClaimAmount() == null) {
            vehicle.setAccidentClaimAmount(0.0);
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        redirectAttributes.addFlashAttribute(
                "message", successMessage);

        return "redirect:/vehicles/details/"
                + savedVehicle.getVehicleId();
    }
}