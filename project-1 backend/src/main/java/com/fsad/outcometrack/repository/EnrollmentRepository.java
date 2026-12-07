package com.fsad.outcometrack.repository;

import com.fsad.outcometrack.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);

    Optional<Enrollment> findByCourseIdAndStudentId(Long courseId, Long studentId);

    @Query("""
            select e from Enrollment e join fetch e.student s
            where e.course.id = :courseId order by s.fullName
            """)
    List<Enrollment> findByCourseIdWithStudent(@Param("courseId") Long courseId);

    @Query("select count(distinct e.student.id) from Enrollment e where e.course.id in :courseIds")
    long countDistinctStudents(@Param("courseIds") List<Long> courseIds);

    @Modifying
    @Query("delete from Enrollment e where e.student.id = :studentId")
    void deleteByStudentId(@Param("studentId") Long studentId);
}
