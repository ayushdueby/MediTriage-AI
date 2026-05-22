package com.healthcare.triage.repository;

import com.healthcare.triage.model.SymptomAnalysis;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SymptomAnalysisRepository extends MongoRepository<SymptomAnalysis, String> {
    List<SymptomAnalysis> findAllByOrderByCreatedAtDesc();
    List<SymptomAnalysis> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<SymptomAnalysis> findBySeverity(String severity);
}
