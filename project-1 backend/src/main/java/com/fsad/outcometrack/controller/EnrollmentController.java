package com.fsad.outcometrack.controller;

import com.fsad.outcometrack.dto.course.EnrolledStudentResponse;
import com.fsad.outcometrack.dto.course.EnrollmentRequest;
import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses/{courseId}")
@PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/students")
    public List<EnrolledStudentResponse> list(@PathVariable Long courseId, @AuthenticationPrincipal UserPrincipal user) {
        return enrollmentService.list(courseId, user);
    }

    @PostMapping("/enrollments")
    public List<EnrolledStudentResponse> enroll(@PathVariable Long courseId, @Valid @RequestBody EnrollmentRequest request,
                                                @AuthenticationPrincipal UserPrincipal user) {
        return enrollmentService.enroll(courseId, request.studentIds(), user);
    }

    @DeleteMapping("/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long courseId, @PathVariable Long studentId,
                         @AuthenticationPrincipal UserPrincipal user) {
        enrollmentService.unenroll(courseId, studentId, user);
    }
}
