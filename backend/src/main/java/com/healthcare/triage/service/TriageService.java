package com.healthcare.triage.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthcare.triage.dto.TriageRequest;
import com.healthcare.triage.model.SymptomAnalysis;
import com.healthcare.triage.repository.SymptomAnalysisRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TriageService {

    private final SymptomAnalysisRepository repository;
    private final GroqClient groqClient;
    private final ObjectMapper objectMapper;

    public TriageService(SymptomAnalysisRepository repository, GroqClient groqClient, ObjectMapper objectMapper) {
        this.repository = repository;
        this.groqClient = groqClient;
        this.objectMapper = objectMapper;
    }

    public SymptomAnalysis analyzeSymptoms(TriageRequest request) {
        String aiResponse = groqClient.analyze(request.getSymptoms());
        SymptomAnalysis analysis = parseAiResponse(aiResponse);
        analysis.setSymptoms(request.getSymptoms());
        analysis.setSessionId(UUID.randomUUID().toString());
        analysis.setUserLatitude(request.getLatitude());
        analysis.setUserLongitude(request.getLongitude());
        analysis.setAiRawResponse(aiResponse);
        analysis.setCreatedAt(LocalDateTime.now());
        return repository.save(analysis);
    }

    private SymptomAnalysis parseAiResponse(String aiResponse) {
        SymptomAnalysis analysis = new SymptomAnalysis();
        try {
            String jsonStr = aiResponse.trim();
            if (jsonStr.startsWith("```")) {
                jsonStr = jsonStr.replaceAll("(?s)^```[a-z]*\\n?", "").replaceAll("```$", "").trim();
            }
            JsonNode node = objectMapper.readTree(jsonStr);
            analysis.setSeverity(node.path("severity").asText("MODERATE"));
            analysis.setSeverityScore(node.path("severityScore").asInt(5));
            analysis.setRecommendedSpecialty(node.path("recommendedSpecialty").asText("General Practitioner"));
            analysis.setSpecialtyReason(node.path("specialtyReason").asText(""));
            analysis.setUrgencyMessage(node.path("urgencyMessage").asText(""));

            List<String> redFlags = new ArrayList<>();
            node.path("redFlags").forEach(n -> redFlags.add(n.asText()));
            analysis.setRedFlags(redFlags);

            List<String> tests = new ArrayList<>();
            node.path("suggestedTests").forEach(n -> tests.add(n.asText()));
            analysis.setSuggestedTests(tests);

            List<String> remedies = new ArrayList<>();
            node.path("homeRemedies").forEach(n -> remedies.add(n.asText()));
            analysis.setHomeRemedies(remedies);
        } catch (Exception e) {
            analysis.setSeverity("MODERATE");
            analysis.setSeverityScore(5);
            analysis.setRecommendedSpecialty("General Practitioner");
            analysis.setSpecialtyReason("Unable to parse AI response");
            analysis.setUrgencyMessage("Please consult a healthcare provider");
            analysis.setRedFlags(new ArrayList<>());
            analysis.setSuggestedTests(new ArrayList<>());
            analysis.setHomeRemedies(new ArrayList<>());
        }
        return analysis;
    }

    public List<SymptomAnalysis> getHistory() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<SymptomAnalysis> getById(String id) {
        return repository.findById(id);
    }
}
