package com.healthcare.triage.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.healthcare.triage.dto.AnalyticsSummary;
import com.healthcare.triage.dto.TriageRequest;
import com.healthcare.triage.model.SymptomAnalysis;
import com.healthcare.triage.service.AnalyticsService;
import com.healthcare.triage.service.TriageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.healthcare.triage.config.CorsConfig;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {TriageController.class, AnalyticsController.class})
@Import(CorsConfig.class)
class TriageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TriageService triageService;

    @MockBean
    private AnalyticsService analyticsService;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void testAnalyzeEndpoint_returns200() throws Exception {
        SymptomAnalysis analysis = new SymptomAnalysis();
        analysis.setId("test-id");
        analysis.setSeverity("HIGH");
        analysis.setSeverityScore(7);
        analysis.setRecommendedSpecialty("Cardiologist");
        analysis.setRedFlags(List.of());
        analysis.setSuggestedTests(List.of("ECG"));
        analysis.setHomeRemedies(List.of());

        when(triageService.analyzeSymptoms(any())).thenReturn(analysis);

        TriageRequest request = new TriageRequest();
        request.setSymptoms("chest pain and shortness of breath");
        request.setLatitude(28.6139);
        request.setLongitude(77.2090);

        mockMvc.perform(post("/api/triage/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.severity").value("HIGH"));
    }

    @Test
    void testAnalyzeEndpoint_withEmptySymptoms_returns400() throws Exception {
        String body = "{\"symptoms\": \"\", \"latitude\": 28.6139, \"longitude\": 77.2090}";

        mockMvc.perform(post("/api/triage/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testHistoryEndpoint_returnsList() throws Exception {
        SymptomAnalysis a1 = new SymptomAnalysis();
        a1.setId("id-1");
        a1.setSeverity("LOW");
        a1.setRedFlags(List.of());
        a1.setSuggestedTests(List.of());
        a1.setHomeRemedies(List.of());

        when(triageService.getHistory()).thenReturn(List.of(a1));

        mockMvc.perform(get("/api/triage/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value("id-1"));
    }

    @Test
    void testAnalyticsEndpoint_returns200() throws Exception {
        AnalyticsSummary summary = new AnalyticsSummary();
        summary.setTotalAnalyses(10);
        summary.setSeverityBreakdown(Map.of("HIGH", 5L, "LOW", 5L));
        summary.setTopSpecialties(List.of(new AnalyticsSummary.SpecialtyCount("Cardiologist", 5)));
        summary.setAverageSeverityScore(5.5);
        summary.setRedFlagRate(0.2);

        when(analyticsService.getSummary()).thenReturn(summary);

        mockMvc.perform(get("/api/analytics/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAnalyses").value(10));
    }
}
