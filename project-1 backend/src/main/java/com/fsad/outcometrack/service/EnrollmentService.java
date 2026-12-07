package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.course.EnrolledStudentResponse;
import com.fsad.outcometrack.entity.Course;
import com.fsad.outcometrack.entity.Enrollment;
import com.fsad.outcometrack.entity.User;
import com.fsad.outcometrack.entity.enums.Role;
import com.fsad.outcometrack.exception.BadRequestException;
import com.fsad.outcometrack.exception.ResourceNotFoundException;
import com.fsad.outcometrack.mapper.DtoMapper;
import com.fsad.outcometrack.repository.EnrollmentRepository;
import com.fsad.outcometrack.repository.ScoreRepository;
import com.fsad.outcometrack.repository.UserRepository;
import com.fsad.outcometrack.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final ScoreRepository scoreRepository;
    private final CourseAccessGuard guard;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, UserRepository userRepository,
                             ScoreRepository scoreRepository, CourseAccessGuard guard) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.scoreRepository = scoreRepository;
        this.guard = guard;
    }

    @Transactional(readOnly = true)
    public List<EnrolledStudentResponse> list(Long courseId, UserPrincipal user) {
        guard.requireManageable(courseId, user);
        return enrollmentRepository.findByCourseIdWithStudent(courseId).stream()
                .map(DtoMapper::toEnrolledStudent).toList();
    }

    /** Enrolls the given students; already-enrolled ones are skipped. Returns the full roster. */
    @Transactional
    public List<EnrolledStudentResponse> enroll(Long courseId, List<Long> studentIds, UserPrincipal user) {
        Course course = guard.requireManageable(courseId, user);
        for (Long studentId : new LinkedHashSet<>(studentIds)) {
            User student = userRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
            if (student.getRole() != Role.STUDENT) {
                throw new BadRequestException(student.getFullName() + " is not a student");
            }
            if (!enrollmentRepository.existsByCourseIdAndStudentId(courseId, studentId)) {
                enrollmentRepository.save(new Enrollment(course, student));
            }
        }
        return enrollmentRepository.findByCourseIdWithStudent(courseId).stream()
                .map(DtoMapper::toEnrolledStudent).toList();
    }

    /** Removes a student from a course along with their scores in it. */
    @Transactional
    public void unenroll(Long courseId, Long studentId, UserPrincipal user) {
        guard.requireManageable(courseId, user);
        Enrollment enrollment = enrollmentRepository.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "student " + studentId));
        scoreRepository.deleteByCourseIdAndStudentId(courseId, studentId);
        enrollmentRepository.delete(enrollment);
    }
}
