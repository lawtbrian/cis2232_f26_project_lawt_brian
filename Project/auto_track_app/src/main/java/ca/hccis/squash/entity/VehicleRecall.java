
package ca.hccis.squash.entity;

/**
 * Represents a vehicle safety recall retrieved from the NHTSA API.
 * Stores recall details, vehicle information and safety warnings.
 *
 * @author Brian Lawt
 * @since 20261207
 * Course: CIS-2232
 * Assignment 4 - External API Integration
 */
public class VehicleRecall {

    private String manufacturer;
    private String campaignNumber;
    private boolean parkIt;
    private boolean parkOutSide;
    private boolean overTheAirUpdate;
    private String reportReceivedDate;
    private String component;
    private String summary;
    private String consequence;
    private String remedy;
    private String notes;
    private String modelYear;
    private String make;
    private String model;

    // Default constructor
    public VehicleRecall() {
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getCampaignNumber() {
        return campaignNumber;
    }

    public void setCampaignNumber(String campaignNumber) {
        this.campaignNumber = campaignNumber;
    }

    public boolean isParkIt() {
        return parkIt;
    }

    public void setParkIt(boolean parkIt) {
        this.parkIt = parkIt;
    }

    public boolean isParkOutSide() {
        return parkOutSide;
    }

    public void setParkOutSide(boolean parkOutSide) {
        this.parkOutSide = parkOutSide;
    }

    public boolean isOverTheAirUpdate() {
        return overTheAirUpdate;
    }

    public void setOverTheAirUpdate(boolean overTheAirUpdate) {
        this.overTheAirUpdate = overTheAirUpdate;
    }

    public String getReportReceivedDate() {
        return reportReceivedDate;
    }

    public void setReportReceivedDate(String reportReceivedDate) {
        this.reportReceivedDate = reportReceivedDate;
    }

    public String getComponent() {
        return component;
    }

    public void setComponent(String component) {
        this.component = component;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getConsequence() {
        return consequence;
    }

    public void setConsequence(String consequence) {
        this.consequence = consequence;
    }

    public String getRemedy() {
        return remedy;
    }

    public void setRemedy(String remedy) {
        this.remedy = remedy;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getModelYear() {
        return modelYear;
    }

    public void setModelYear(String modelYear) {
        this.modelYear = modelYear;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}

