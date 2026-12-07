package com.fsad.outcometrack.repository;

import com.fsad.outcometrack.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByTeacherId(Long teacherId);

    @Query("select c from Course c join fetch c.teacher order by c.code")
    List<Course> findAllWithTeacher();

    @Query("select c from Course c join fetch c.teacher where c.teacher.id = :teacherId order by c.code")
    List<Course> findByTeacherId(@Param("teacherId") Long teacherId);

    @Query("""
            select c from Enrollment e join e.course c join fetch c.teacher
            where e.student.id = :studentId order by c.code
            """)
    List<Course> findByStudentId(@Param("studentId") Long studentId);
}
