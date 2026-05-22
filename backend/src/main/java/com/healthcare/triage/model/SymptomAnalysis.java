package com.healthcare.triage.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "symptom_analyses")
public class SymptomAnalysis {

    @Id
    private String id;
    private String sessionId;
    private String symptoms;
    private String severity;
    private int severityScore;
    private String recommendedSpecialty;
    private String specialtyReason;
    private String urgencyMessage;
    private List<String> redFlags;
    private List<String> suggestedTests;
    private List<String> homeRemedies;
    private String aiRawResponse;
    private LocalDateTime createdAt;
    private Double userLatitude;
    private Double userLongitude;

    public SymptomAnalysis() {
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public int getSeverityScore() { return severityScore; }
    public void setSeverityScore(int severityScore) { this.severityScore = severityScore; }

    public String getRecommendedSpecialty() { return recommendedSpecialty; }
    public void setRecommendedSpecialty(String recommendedSpecialty) { this.recommendedSpecialty = recommendedSpecialty; }

    public String getSpecialtyReason() { return specialtyReason; }
    public void setSpecialtyReason(String specialtyReason) { this.specialtyReason = specialtyReason; }

    public String getUrgencyMessage() { return urgencyMessage; }
    public void setUrgencyMessage(String urgencyMessage) { this.urgencyMessage = urgencyMessage; }

    public List<String> getRedFlags() { return redFlags; }
    public void setRedFlags(List<String> redFlags) { this.redFlags = redFlags; }

    public List<String> getSuggestedTests() { return suggestedTests; }
    public void setSuggestedTests(List<String> suggestedTests) { this.suggestedTests = suggestedTests; }

    public List<String> getHomeRemedies() { return homeRemedies; }
    public void setHomeRemedies(List<String> homeRemedies) { this.homeRemedies = homeRemedies; }

    public String getAiRawResponse() { return aiRawResponse; }
    public void setAiRawResponse(String aiRawResponse) { this.aiRawResponse = aiRawResponse; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Double getUserLatitude() { return userLatitude; }
    public void setUserLatitude(Double userLatitude) { this.userLatitude = userLatitude; }

    public Double getUserLongitude() { return userLongitude; }
    public void setUserLongitude(Double userLongitude) { this.userLongitude = userLongitude; }
}
