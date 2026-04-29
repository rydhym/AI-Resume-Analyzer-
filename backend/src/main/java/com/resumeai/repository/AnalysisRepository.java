package com.resumeai.repository;

import com.resumeai.model.AnalysisRecord;
import com.resumeai.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Data access for AnalysisRecord entity.
 */
public interface AnalysisRepository extends JpaRepository<AnalysisRecord, Long> {
    List<AnalysisRecord> findByUserOrderByAnalyzedAtDesc(User user);
}
