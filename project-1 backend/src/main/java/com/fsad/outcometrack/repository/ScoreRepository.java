package com.fsad.outcometrack.repository;

import com.fsad.outcometrack.entity.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    @Query("""
            select s from Score s join fetch s.assessment a join fetch s.student
            where a.course.id = :courseId
            """)
    List<Score> findByCourseId(@Param("courseId") Long courseId);

    @Query("""
            select s from Score s join fetch s.student st
            where s.assessment.id = :assessmentId order by st.fullName
            """)
    List<Score> findByAssessmentId(@Param("assessmentId") Long assessmentId);

    @Modifying
    @Query("""
            delete from Score s where s.student.id = :studentId
              and s.assessment.id in (select a.id from Assessment a where a.course.id = :courseId)
            """)
    void deleteByCourseIdAndStudentId(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    @Modifying
    @Query("delete from Score s where s.student.id = :studentId")
    void deleteByStudentId(@Param("studentId") Long studentId);

    @Modifying
    @Query("update Score s set s.gradedBy = null where s.gradedBy.id = :userId")
    void clearGrader(@Param("userId") Long userId);
}
