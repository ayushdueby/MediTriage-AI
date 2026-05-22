package com.healthcare.triage.dto;

import java.util.List;
import java.util.Map;

public class AnalyticsSummary {

    private long totalAnalyses;
    private Map<String, Long> severityBreakdown;
    private List<SpecialtyCount> topSpecialties;
    private double averageSeverityScore;
    private double redFlagRate;

    public long getTotalAnalyses() { return totalAnalyses; }
    public void setTotalAnalyses(long totalAnalyses) { this.totalAnalyses = totalAnalyses; }

    public Map<String, Long> getSeverityBreakdown() { return severityBreakdown; }
    public void setSeverityBreakdown(Map<String, Long> severityBreakdown) { this.severityBreakdown = severityBreakdown; }

    public List<SpecialtyCount> getTopSpecialties() { return topSpecialties; }
    public void setTopSpecialties(List<SpecialtyCount> topSpecialties) { this.topSpecialties = topSpecialties; }

    public double getAverageSeverityScore() { return averageSeverityScore; }
    public void setAverageSeverityScore(double averageSeverityScore) { this.averageSeverityScore = averageSeverityScore; }

    public double getRedFlagRate() { return redFlagRate; }
    public void setRedFlagRate(double redFlagRate) { this.redFlagRate = redFlagRate; }

    public static class SpecialtyCount {
        private String specialty;
        private long count;

        public SpecialtyCount(String specialty, long count) {
            this.specialty = specialty;
            this.count = count;
        }

        public String getSpecialty() { return specialty; }
        public void setSpecialty(String specialty) { this.specialty = specialty; }

        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }
    }
}
