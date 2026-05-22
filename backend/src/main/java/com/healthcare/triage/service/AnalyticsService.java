package com.healthcare.triage.service;

import com.healthcare.triage.dto.AnalyticsSummary;
import com.healthcare.triage.dto.TrendData;
import com.healthcare.triage.model.SymptomAnalysis;
import com.healthcare.triage.repository.SymptomAnalysisRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final SymptomAnalysisRepository repository;

    public AnalyticsService(SymptomAnalysisRepository repository) {
        this.repository = repository;
    }

    public AnalyticsSummary getSummary() {
        List<SymptomAnalysis> all = repository.findAll();
        AnalyticsSummary summary = new AnalyticsSummary();

        summary.setTotalAnalyses(all.size());

        Map<String, Long> severityBreakdown = all.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getSeverity() != null ? a.getSeverity() : "UNKNOWN",
                        Collectors.counting()
                ));
        summary.setSeverityBreakdown(severityBreakdown);

        Map<String, Long> specialtyCounts = all.stream()
                .filter(a -> a.getRecommendedSpecialty() != null)
                .collect(Collectors.groupingBy(SymptomAnalysis::getRecommendedSpecialty, Collectors.counting()));

        List<AnalyticsSummary.SpecialtyCount> topSpecialties = specialtyCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> new AnalyticsSummary.SpecialtyCount(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
        summary.setTopSpecialties(topSpecialties);

        double avgScore = all.stream()
                .mapToInt(SymptomAnalysis::getSeverityScore)
                .average()
                .orElse(0.0);
        summary.setAverageSeverityScore(Math.round(avgScore * 10.0) / 10.0);

        long withRedFlags = all.stream()
                .filter(a -> a.getRedFlags() != null && !a.getRedFlags().isEmpty())
                .count();
        double redFlagRate = all.isEmpty() ? 0.0 : (double) withRedFlags / all.size();
        summary.setRedFlagRate(Math.round(redFlagRate * 100.0) / 100.0);

        return summary;
    }

    public List<TrendData> getTrends() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<SymptomAnalysis> recent = repository.findByCreatedAtBetween(thirtyDaysAgo, LocalDateTime.now());

        Map<String, Long> countByDate = recent.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getCreatedAt().toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE),
                        Collectors.counting()
                ));

        List<TrendData> trends = new ArrayList<>();
        LocalDate start = LocalDate.now().minusDays(29);
        for (int i = 0; i < 30; i++) {
            String date = start.plusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE);
            trends.add(new TrendData(date, countByDate.getOrDefault(date, 0L)));
        }
        return trends;
    }
}
