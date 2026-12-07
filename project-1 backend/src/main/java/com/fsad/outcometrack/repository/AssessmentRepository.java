package com.fsad.outcometrack.repository;

import com.fsad.outcometrack.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    @Query("select a from Assessment a where a.course.id = :courseId order by a.conductedOn asc nulls last, a.id asc")
    List<Assessment> findByCourseIdOrdered(@Param("courseId") Long courseId);

    @Query("select count(a) from Assessment a where a.course.id in :courseIds")
    long countByCourseIds(@Param("courseIds") List<Long> courseIds);
}
