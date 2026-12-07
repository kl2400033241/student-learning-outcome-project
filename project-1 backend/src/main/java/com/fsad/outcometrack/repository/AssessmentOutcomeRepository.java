package com.fsad.outcometrack.repository;

import com.fsad.outcometrack.entity.AssessmentOutcome;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssessmentOutcomeRepository extends JpaRepository<AssessmentOutcome, Long> {

    @Query("""
            select m from AssessmentOutcome m
            join fetch m.assessment a join fetch m.learningOutcome o
            where a.course.id = :courseId
            """)
    List<AssessmentOutcome> findByCourseId(@Param("courseId") Long courseId);
}
