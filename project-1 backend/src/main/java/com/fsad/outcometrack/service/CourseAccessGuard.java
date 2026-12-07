package com.fsad.outcometrack.service;

import com.fsad.outcometrack.entity.Assessment;
import com.fsad.outcometrack.entity.Course;
import com.fsad.outcometrack.entity.LearningOutcome;
import com.fsad.outcometrack.exception.ForbiddenException;
import com.fsad.outcometrack.exception.ResourceNotFoundException;
import com.fsad.outcometrack.repository.AssessmentRepository;
import com.fsad.outcometrack.repository.CourseRepository;
import com.fsad.outcometrack.repository.EnrollmentRepository;
import com.fsad.outcometrack.repository.LearningOutcomeRepository;
import com.fsad.outcometrack.security.UserPrincipal;
import org.springframework.stereotype.Component;

/**
 * Row-level authorization: admins can touch everything, teachers only the courses they own,
 * students only courses they are enrolled in (read-only).
 */
@Component
public class CourseAccessGuard {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssessmentRepository assessmentRepository;
    private final LearningOutcomeRepository outcomeRepository;

    public CourseAccessGuard(CourseRepository courseRepository, EnrollmentRepository enrollmentRepository,
                             AssessmentRepository assessmentRepository, LearningOutcomeRepository outcomeRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.assessmentRepository = assessmentRepository;
        this.outcomeRepository = outcomeRepository;
    }

    public Course findCourse(Long courseId) {
        return courseRepository.findById(courseId).orElseThrow(() -> new ResourceNotFoundException("Course", courseId));
    }

    /** Course the user may modify (admin, or the owning teacher). */
    public Course requireManageable(Long courseId, UserPrincipal user) {
        Course course = findCourse(courseId);
        checkManage(course, user);
        return course;
    }

    /** Course the user may read (admin, owning teacher, or enrolled student). */
    public Course requireViewable(Long courseId, UserPrincipal user) {
        Course course = findCourse(courseId);
        if (user.isStudent()) {
            if (!enrollmentRepository.existsByCourseIdAndStudentId(courseId, user.getId())) {
                throw new ForbiddenException("You are not enrolled in this course");
            }
        } else {
            checkManage(course, user);
        }
        return course;
    }

    public Assessment requireManageableAssessment(Long assessmentId, UserPrincipal user) {
        Assessment a = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", assessmentId));
        checkManage(a.getCourse(), user);
        return a;
    }

    public Assessment requireViewableAssessment(Long assessmentId, UserPrincipal user) {
        Assessment a = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", assessmentId));
        requireViewable(a.getCourse().getId(), user);
        return a;
    }

    public LearningOutcome requireManageableOutcome(Long outcomeId, UserPrincipal user) {
        LearningOutcome o = outcomeRepository.findById(outcomeId)
                .orElseThrow(() -> new ResourceNotFoundException("Learning outcome", outcomeId));
        checkManage(o.getCourse(), user);
        return o;
    }

    private void checkManage(Course course, UserPrincipal user) {
        if (user.isAdmin()) {
            return;
        }
        if (user.isTeacher() && course.getTeacher().getId().equals(user.getId())) {
            return;
        }
        throw new ForbiddenException("You do not have access to this course");
    }
}
