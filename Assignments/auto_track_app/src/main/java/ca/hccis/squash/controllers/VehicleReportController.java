/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: VehicleReportController.java
 * Author: Brian Lawt
 * Date: December 13, 2026
 *
 * Purpose:
 * Handles vehicle search and cost comparison reports
 * using Spring MVC and JDBC. Displays report results,
 * calculates chart scaling values, and exports reports
 * to text files.
 */

package ca.hccis.squash.controllers;

import ca.hccis.squash.dao.VehicleReportDAO;
import ca.hccis.squash.util.VehicleReportFileWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Controller responsible for generating vehicle search
 * and cost comparison reports, displaying report results,
 * and exporting reports to text files.
 *
 * @author Brian Lawt
 * @since 2026-10-27
 */
@Controller
public class VehicleReportController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(VehicleReportController.class);

    // Column indexes returned by VehicleReportDAO.
    private static final int TOTAL_COST_INDEX = 8;
    private static final int MARKET_VALUE_INDEX = 9;

    private final VehicleReportDAO vehicleReportDAO =
            new VehicleReportDAO();

    /**
     * Displays the vehicle search input form.
     *
     * @return The vehicle search template
     */
    @GetMapping("/reports/search")
    public String showVehicleSearch() {

        return "report/vehicleSearch";
    }

    /**
     * Processes the vehicle search and displays matching records.
     * Attempts to save the search results to a text file.
     *
     * @param searchText Vehicle make or model entered by the user
     * @param model Model used to pass report results to the view
     * @return The vehicle search results template
     */
    @GetMapping("/reports/search/results")
    public String searchVehicles(
            @RequestParam("searchText") String searchText,
            Model model) {

        try {

            // Retrieve matching vehicles using JDBC.
            List<String[]> vehicles =
                    vehicleReportDAO.searchVehicles(searchText);

            model.addAttribute("vehicles", vehicles);
            model.addAttribute("searchText", searchText);

            // Save the vehicle search report to a text file.
            try {

                VehicleReportFileWriter.saveSearchReport(
                        searchText, vehicles);

                model.addAttribute(
                        "message",
                        "Report saved successfully.");

            } catch (IOException e) {

                LOGGER.error(
                        "Unable to save vehicle search report.", e);

                model.addAttribute(
                        "message",
                        "Report displayed, but could not be saved.");
            }

        } catch (SQLException e) {

            LOGGER.error(
                    "Unable to retrieve vehicles for search report.", e);

            model.addAttribute(
                    "error",
                    "Unable to retrieve vehicle information.");
        }

        return "report/vehicleSearch";
    }

    /**
     * Displays the vehicle cost comparison report page.
     *
     * @return The vehicle cost comparison template
     */
    @GetMapping("/reports/comparison")
    public String showVehicleComparison() {

        return "report/vehicleCostComparison";
    }

    /**
     * Retrieves matching vehicles and compares their total
     * estimated costs against their market values.
     * Calculates chart scaling and attempts to save the report
     * to a text file.
     *
     * @param searchText Vehicle make or model entered by the user
     * @param model Model used to pass report results to the view
     * @return The vehicle cost comparison template
     */
    @GetMapping("/reports/comparison/results")
    public String compareVehicles(
            @RequestParam(value = "searchText", defaultValue = "")
            String searchText,
            Model model) {

        try {

            // Retrieve matching vehicles using JDBC.
            List<String[]> vehicles =
                    vehicleReportDAO.searchVehicles(searchText);

            // Calculate the maximum value used to scale the chart.
            double chartMax = calculateChartMaximum(vehicles);

            model.addAttribute("vehicles", vehicles);
            model.addAttribute("searchText", searchText);
            model.addAttribute("chartMax", chartMax);

            // Save the vehicle cost comparison report to a text file.
            try {

                VehicleReportFileWriter.saveComparisonReport(
                        searchText, vehicles);

                model.addAttribute(
                        "message",
                        "Comparison report saved successfully.");

            } catch (IOException e) {

                LOGGER.error(
                        "Unable to save vehicle cost comparison report.", e);

                model.addAttribute(
                        "message",
                        "Comparison report displayed, but could not be saved.");
            }

        } catch (SQLException e) {

            LOGGER.error(
                    "Unable to retrieve vehicles for comparison report.", e);

            model.addAttribute(
                    "error",
                    "Unable to retrieve vehicle information.");
        }

        return "report/vehicleCostComparison";
    }

    /**
     * Determines the highest total estimated cost or market value
     * among the supplied vehicles for scaling the comparison chart.
     * A minimum value of one prevents division by zero.
     *
     * @param vehicles Vehicle records retrieved from the database
     * @return The maximum value used to scale the chart
     */
    private double calculateChartMaximum(List<String[]> vehicles) {

        double chartMax = 1.0;

        for (String[] vehicle : vehicles) {

            double totalCost =
                    Double.parseDouble(vehicle[TOTAL_COST_INDEX]);

            double marketValue =
                    Double.parseDouble(vehicle[MARKET_VALUE_INDEX]);

            chartMax = Math.max(
                    chartMax,
                    Math.max(totalCost, marketValue));
        }

        return chartMax;
    }
}