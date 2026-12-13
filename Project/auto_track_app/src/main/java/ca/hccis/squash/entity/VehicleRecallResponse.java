
package ca.hccis.squash.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the complete JSON response from the NHTSA Vehicle Recalls API.
 * Stores the recall count, response message and list of vehicle recalls.
 *
 * @author Brian Lawt
 * @since 20261207
 * Course: CIS-2232
 * Assignment 4 - External API Integration
 */
public class VehicleRecallResponse {

    private int count;
    private String message;
    private List<VehicleRecall> results = new ArrayList<>();

    // Default constructor
    public VehicleRecallResponse() {
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<VehicleRecall> getResults() {
        return results;
    }

    public void setResults(List<VehicleRecall> results) {
        this.results = results;
    }
}
