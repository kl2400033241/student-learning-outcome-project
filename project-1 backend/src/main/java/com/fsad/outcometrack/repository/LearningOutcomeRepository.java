package com.fsad.outcometrack.repository;

import com.fsad.outcometrack.entity.LearningOutcome;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningOutcomeRepository extends JpaRepository<LearningOutcome, Long> {

    List<LearningOutcome> findByCourseIdOrderByCodeAsc(Long courseId);

    boolean existsByCourseIdAndCodeIgnoreCase(Long courseId, String code);
}
