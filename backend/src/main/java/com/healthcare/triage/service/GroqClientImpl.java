package com.healthcare.triage.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GroqClientImpl implements GroqClient {

    private static final Logger log = LoggerFactory.getLogger(GroqClientImpl.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.api.url}")
    private String groqApiUrl;

    @Value("${groq.model}")
    private String groqModel;

    private static final String SYSTEM_PROMPT = """
            You are a medical triage AI assistant. Analyze symptoms and respond ONLY in the following JSON format with no extra text:
            {
              "severity": "CRITICAL|HIGH|MODERATE|LOW",
              "severityScore": <1-10>,
              "recommendedSpecialty": "<medical specialty>",
              "specialtyReason": "<why this specialty>",
              "urgencyMessage": "<what the patient should do right now>",
              "redFlags": ["<flag1>", "<flag2>"],
              "suggestedTests": ["<test1>", "<test2>"],
              "homeRemedies": ["<remedy1>", "<remedy2>"]
            }
            Severity rules: CRITICAL = life-threatening, go to ER immediately. HIGH = see doctor today. MODERATE = see doctor within 48 hours. LOW = home care with monitoring.
            For CRITICAL or HIGH severity, homeRemedies must be an empty array.
            """;

    public GroqClientImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public String analyze(String symptoms) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey);

            Map<String, Object> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);

            Map<String, Object> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", "Patient symptoms: " + symptoms);

            Map<String, Object> body = new HashMap<>();
            body.put("model", groqModel);
            body.put("messages", List.of(systemMsg, userMsg));
            body.put("temperature", 0.3);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            log.info("Calling Groq API with model: {}", groqModel);
            ResponseEntity<String> response = restTemplate.exchange(groqApiUrl, HttpMethod.POST, entity, String.class);
            log.info("Groq response status: {}", response.getStatusCode());
            JsonNode root = objectMapper.readTree(response.getBody());
            String content = root.path("choices").get(0).path("message").path("content").asText();
            log.info("Groq AI response: {}", content);
            return content;
        } catch (HttpClientErrorException e) {
            log.error("Groq API HTTP error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return buildFallback(symptoms);
        } catch (Exception e) {
            log.error("Groq API call failed: {}", e.getMessage(), e);
            return buildFallback(symptoms);
        }
    }

    private String buildFallback(String symptoms) {
        String lower = symptoms.toLowerCase();
        String severity = lower.contains("chest pain") || lower.contains("shortness of breath") ? "CRITICAL" :
                lower.contains("fever") || lower.contains("severe") ? "HIGH" :
                lower.contains("headache") || lower.contains("nausea") ? "MODERATE" : "LOW";
        int score = severity.equals("CRITICAL") ? 9 : severity.equals("HIGH") ? 7 : severity.equals("MODERATE") ? 5 : 3;
        return String.format("""
                {"severity": "%s", "severityScore": %d, "recommendedSpecialty": "General Practitioner",
                 "specialtyReason": "Initial evaluation needed", "urgencyMessage": "Please consult a healthcare provider",
                 "redFlags": [], "suggestedTests": ["Complete Blood Count"], "homeRemedies": %s}
                """, severity, score, severity.equals("CRITICAL") || severity.equals("HIGH") ? "[]" : "[\"Rest\", \"Stay hydrated\"]");
    }
}
