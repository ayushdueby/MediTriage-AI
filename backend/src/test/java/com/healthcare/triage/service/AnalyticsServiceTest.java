package com.healthcare.triage.service;

import com.healthcare.triage.dto.AnalyticsSummary;
import com.healthcare.triage.dto.TrendData;
import com.healthcare.triage.model.SymptomAnalysis;
import com.healthcare.triage.repository.SymptomAnalysisRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private SymptomAnalysisRepository repository;

    @InjectMocks
    private AnalyticsService analyticsService;

    private SymptomAnalysis makeAnalysis(String severity, int score, String specialty, List<String> redFlags) {
        SymptomAnalysis a = new SymptomAnalysis();
        a.setSeverity(severity);
        a.setSeverityScore(score);
        a.setRecommendedSpecialty(specialty);
        a.setRedFlags(redFlags);
        a.setCreatedAt(LocalDateTime.now());
        return a;
    }

    @Test
    void testGetSummary_returnsCorrectTotalCount() {
        List<SymptomAnalysis> analyses = Arrays.asList(
                makeAnalysis("CRITICAL", 9, "Cardiologist", List.of("Chest tightness")),
                makeAnalysis("HIGH", 7, "Neurologist", List.of()),
                makeAnalysis("LOW", 2, "General Practitioner", List.of())
        );
        when(repository.findAll()).thenReturn(analyses);

        AnalyticsSummary summary = analyticsService.getSummary();

        assertEquals(3, summary.getTotalAnalyses());
    }

    @Test
    void testGetSummary_severityBreakdownSumsToTotal() {
        List<SymptomAnalysis> analyses = Arrays.asList(
                makeAnalysis("CRITICAL", 9, "Cardiologist", List.of()),
                makeAnalysis("HIGH", 7, "Neurologist", List.of()),
                makeAnalysis("MODERATE", 5, "General Practitioner", List.of()),
                makeAnalysis("LOW", 2, "Dermatologist", List.of())
        );
        when(repository.findAll()).thenReturn(analyses);

        AnalyticsSummary summary = analyticsService.getSummary();

        long breakdownSum = summary.getSeverityBreakdown().values().stream().mapToLong(Long::longValue).sum();
        assertEquals(summary.getTotalAnalyses(), breakdownSum);
    }

    @Test
    void testGetTrends_returns30DaysOfData() {
        when(repository.findByCreatedAtBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        List<TrendData> trends = analyticsService.getTrends();

        assertEquals(30, trends.size());
    }
}
