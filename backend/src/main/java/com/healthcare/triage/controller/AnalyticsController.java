package com.healthcare.triage.controller;

import com.healthcare.triage.dto.AnalyticsSummary;
import com.healthcare.triage.dto.TrendData;
import com.healthcare.triage.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummary> summary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }

    @GetMapping("/trends")
    public ResponseEntity<List<TrendData>> trends() {
        return ResponseEntity.ok(analyticsService.getTrends());
    }
}
