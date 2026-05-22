package com.healthcare.triage.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.healthcare.triage.dto.TriageRequest;
import com.healthcare.triage.model.SymptomAnalysis;
import com.healthcare.triage.repository.SymptomAnalysisRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TriageServiceTest {

    @Mock
    private SymptomAnalysisRepository repository;

    @Mock
    private GroqClient groqClient;

    private TriageService triageService;

    private static final String CRITICAL_JSON = """
            {"severity": "CRITICAL", "severityScore": 9, "recommendedSpecialty": "Cardiologist",
             "specialtyReason": "Cardiac symptoms detected", "urgencyMessage": "Call 911 immediately",
             "redFlags": ["Chest tightness", "Shortness of breath"], "suggestedTests": ["ECG", "Troponin"], "homeRemedies": []}
            """;

    private static final String HIGH_JSON = """
            {"severity": "HIGH", "severityScore": 7, "recommendedSpecialty": "Neurologist",
             "specialtyReason": "Neurological symptoms", "urgencyMessage": "See a doctor today",
             "redFlags": ["Vision changes"], "suggestedTests": ["MRI Brain"], "homeRemedies": []}
            """;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        triageService = new TriageService(repository, groqClient, objectMapper);
    }

    @Test
    void testAnalyzeSymptoms_returnsCriticalForChestPain() {
        when(groqClient.analyze(anyString())).thenReturn(CRITICAL_JSON);
        when(repository.save(any(SymptomAnalysis.class))).thenAnswer(inv -> inv.getArgument(0));

        TriageRequest request = new TriageRequest();
        request.setSymptoms("chest pain, shortness of breath, dizziness");
        request.setLatitude(28.6139);
        request.setLongitude(77.2090);

        SymptomAnalysis result = triageService.analyzeSymptoms(request);

        assertEquals("CRITICAL", result.getSeverity());
    }

    @Test
    void testAnalyzeSymptoms_savesToMongoDB() {
        when(groqClient.analyze(anyString())).thenReturn(HIGH_JSON);
        when(repository.save(any(SymptomAnalysis.class))).thenAnswer(inv -> inv.getArgument(0));

        TriageRequest request = new TriageRequest();
        request.setSymptoms("severe chest pain");
        request.setLatitude(28.6139);
        request.setLongitude(77.2090);

        triageService.analyzeSymptoms(request);

        verify(repository, times(1)).save(any(SymptomAnalysis.class));
    }

    @Test
    void testAnalyzeSymptoms_parsesSpecialtyCorrectly() {
        when(groqClient.analyze(anyString())).thenReturn(HIGH_JSON);

        ArgumentCaptor<SymptomAnalysis> captor = ArgumentCaptor.forClass(SymptomAnalysis.class);
        when(repository.save(captor.capture())).thenAnswer(inv -> inv.getArgument(0));

        TriageRequest request = new TriageRequest();
        request.setSymptoms("severe headache, blurred vision");
        request.setLatitude(28.6139);
        request.setLongitude(77.2090);

        triageService.analyzeSymptoms(request);

        SymptomAnalysis captured = captor.getValue();
        assertNotNull(captured.getRecommendedSpecialty());
        assertFalse(captured.getRecommendedSpecialty().isBlank());
        assertEquals("Neurologist", captured.getRecommendedSpecialty());
    }
}
