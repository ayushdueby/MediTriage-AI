package com.healthcare.triage.dto;

import jakarta.validation.constraints.NotBlank;

public class TriageRequest {

    @NotBlank(message = "Symptoms cannot be blank")
    private String symptoms;
    private Double latitude;
    private Double longitude;

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
}
