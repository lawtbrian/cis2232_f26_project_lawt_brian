/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 3 - MVC, CRUD, JPA, and Validation
 * File: VehicleController.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Handles vehicle CRUD operations using Spring MVC
 * and Spring Data JPA. Displays vehicle details and
 * calculated results after adding or editing a vehicle.
 */

package ca.hccis.squash.controllers;

import ca.hccis.squash.jpa.entity.Vehicle;
import ca.hccis.squash.repositories.VehicleRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class VehicleController {

    private final VehicleRepository vehicleRepository;

    public VehicleController(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Retrieves all vehicles from the database
     * and displays them on the vehicle list page.
     */
    @GetMapping("/vehicles")
    public String listVehicles(Model model) {

        model.addAttribute("vehicles", vehicleRepository.findAll());

        return "vehicles/list";
    }

    /**
     * Displays the form for adding a new vehicle.
     */
    @GetMapping("/vehicles/add")
    public String showAddForm(Model model) {

        model.addAttribute("vehicle", new Vehicle());

        return "vehicles/form";
    }

    /**
     * Validates and saves a new vehicle.
     * Redirects to the vehicle calculation results.
     */
    @PostMapping("/vehicles/add")
    public String addVehicle(
            @Valid @ModelAttribute("vehicle") Vehicle vehicle,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        vehicle.setVehicleId(null);

        if (bindingResult.hasErrors()) {
            return "vehicles/form";
        }

        if (vehicle.getAccidentClaimAmount() == null) {
            vehicle.setAccidentClaimAmount(0.0);
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        redirectAttributes.addFlashAttribute(
                "message", "Vehicle added successfully.");

        return "redirect:/vehicles/details/"
                + savedVehicle.getVehicleId();
    }

    /**
     * Displays the edit form for an existing vehicle.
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

        if (bindingResult.hasErrors()) {
            return "vehicles/form";
        }

        if (vehicle.getAccidentClaimAmount() == null) {
            vehicle.setAccidentClaimAmount(0.0);
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        redirectAttributes.addFlashAttribute(
                "message", "Vehicle updated successfully.");

        return "redirect:/vehicles/details/"
                + savedVehicle.getVehicleId();
    }

    /**
     * Displays the saved vehicle and its calculation results.
     * Reuses the existing calculation methods in Vehicle.java.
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
     * Uses POST because deletion changes the database.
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
}