
package ca.hccis.squash.service;

import ca.hccis.squash.entity.VehicleRecall;
import ca.hccis.squash.entity.VehicleRecallResponse;
import ca.hccis.squash.util.CisUtilityNetwork;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Connects to the NHTSA Vehicle Recalls API and processes
 * the returned JSON response into Java objects.
 *
 * @author Brian Lawt
 * @since 20261207
 * Course: CIS-2232
 * Assignment 4 - External API Integration
 */
@Service
public class VehicleRecallService {

    private static final String API_URL =
            "https://api.nhtsa.gov/recalls/recallsByVehicle";

    /**
     * Retrieves vehicle recalls by make, model and year.
     *
     * @param make Vehicle manufacturer
     * @param model Vehicle model
     * @param year Vehicle model year
     * @return Response containing recall information
     */
    public VehicleRecallResponse getRecalls(
            String make, String model, int year) {

        // Encode the user's input for the API URL
        String encodedMake = URLEncoder.encode(
                make, StandardCharsets.UTF_8);

        String encodedModel = URLEncoder.encode(
                model, StandardCharsets.UTF_8);

        // Construct the API request
        String url = API_URL
                + "?make=" + encodedMake
                + "&model=" + encodedModel
                + "&modelYear=" + year;

        // Connect to the external API
        String result = CisUtilityNetwork.connectToApiWithStatus(url);

        // Handle unsuccessful API connections
        if (result == null || result.isBlank()) {
            throw new IllegalStateException(
                    "Unable to connect to the NHTSA API. "
                            + "Please try again later.");
        }


        // Process the JSON response
        VehicleRecallResponse response = processJson(result);

        // Display API response attributes to the console
        System.out.println("\n===== NHTSA VEHICLE RECALL RESULTS =====");
        System.out.println("Total Recalls: " + response.getCount());
        System.out.println("API Message: " + response.getMessage());

        for (VehicleRecall recall : response.getResults()) {

            System.out.println("----------------------------------------");

            System.out.println("Manufacturer: "
                    + recall.getManufacturer());

            System.out.println("Campaign Number: "
                    + recall.getCampaignNumber());

            System.out.println("Do Not Drive Warning: "
                    + recall.isParkIt());

            System.out.println("Park Outside Warning: "
                    + recall.isParkOutSide());

            System.out.println("Over-the-Air Update: "
                    + recall.isOverTheAirUpdate());

            System.out.println("Report Received Date: "
                    + recall.getReportReceivedDate());

            System.out.println("Component: "
                    + recall.getComponent());

            System.out.println("Summary: "
                    + recall.getSummary());

            System.out.println("Consequence: "
                    + recall.getConsequence());

            System.out.println("Remedy: "
                    + recall.getRemedy());

            System.out.println("Notes: "
                    + (recall.getNotes() == null
                    || recall.getNotes().isBlank()
                    ? "No additional notes available."
                    : recall.getNotes()));

            System.out.println("Model Year: "
                    + recall.getModelYear());

            System.out.println("Make: "
                    + recall.getMake());

            System.out.println("Model: "
                    + recall.getModel());
        }

        System.out.println("========================================");

        return response;

    }

    /**
     * Processes the JSON response and converts recall
     * records into Java model objects.
     *
     * @param result JSON response from the API
     * @return Processed vehicle recall response
     */
    public VehicleRecallResponse processJson(String result) {

        JSONObject jsonObject = new JSONObject(result);

        VehicleRecallResponse response =
                new VehicleRecallResponse();

        // Process the main JSON object
        response.setCount(jsonObject.getInt("Count"));
        response.setMessage(jsonObject.getString("Message"));

        // Retrieve the array containing individual recalls
        JSONArray jsonArray = jsonObject.getJSONArray("results");

        List<VehicleRecall> recalls = new ArrayList<>();

        // Process each recall object in the JSON array
        for (int i = 0; i < jsonArray.length(); i++) {

            JSONObject recallJson = jsonArray.getJSONObject(i);

            VehicleRecall recall = new VehicleRecall();

            recall.setManufacturer(
                    recallJson.optString("Manufacturer", ""));

            recall.setCampaignNumber(
                    recallJson.optString("NHTSACampaignNumber", ""));

            recall.setParkIt(
                    recallJson.optBoolean("parkIt", false));

            recall.setParkOutSide(
                    recallJson.optBoolean("parkOutSide", false));

            recall.setOverTheAirUpdate(
                    recallJson.optBoolean("overTheAirUpdate", false));

            recall.setReportReceivedDate(
                    recallJson.optString("ReportReceivedDate", ""));

            recall.setComponent(
                    recallJson.optString("Component", ""));

            recall.setSummary(
                    recallJson.optString("Summary", ""));

            recall.setConsequence(
                    recallJson.optString("Consequence", ""));

            recall.setRemedy(
                    recallJson.optString("Remedy", ""));

            recall.setNotes(
                    recallJson.optString("Notes", ""));

            recall.setModelYear(
                    recallJson.optString("ModelYear", ""));

            recall.setMake(
                    recallJson.optString("Make", ""));

            recall.setModel(
                    recallJson.optString("Model", ""));

            // Add the processed recall to the list
            recalls.add(recall);
        }

        response.setResults(recalls);

        return response;
    }
}
