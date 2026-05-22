package com.healthcare.triage.controller;

import com.healthcare.triage.dto.TriageRequest;
import com.healthcare.triage.model.SymptomAnalysis;
import com.healthcare.triage.service.TriageService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/triage")
public class TriageController {

    private final TriageService triageService;

    public TriageController(TriageService triageService) {
        this.triageService = triageService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<SymptomAnalysis> analyze(@Valid @RequestBody TriageRequest request) {
        SymptomAnalysis result = triageService.analyzeSymptoms(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history")
    public ResponseEntity<List<SymptomAnalysis>> history() {
        return ResponseEntity.ok(triageService.getHistory());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SymptomAnalysis> getById(@PathVariable String id) {
        return triageService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
