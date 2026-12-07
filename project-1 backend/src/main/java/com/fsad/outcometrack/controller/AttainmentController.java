package com.fsad.outcometrack.controller;

import com.fsad.outcometrack.dto.attainment.AttainmentMatrixResponse;
import com.fsad.outcometrack.dto.attainment.CourseAttainmentResponse;
import com.fsad.outcometrack.dto.attainment.StudentProgressResponse;
import com.fsad.outcometrack.dto.attainment.TeacherDashboardResponse;
import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.AttainmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
public class AttainmentController {

    private final AttainmentService attainmentService;

    public AttainmentController(AttainmentService attainmentService) {
        this.attainmentService = attainmentService;
    }

    @GetMapping("/courses/{courseId}/attainment")
    public CourseAttainmentResponse course(@PathVariable Long courseId, @AuthenticationPrincipal UserPrincipal user) {
        return attainmentService.courseAttainment(courseId, user);
    }

    @GetMapping("/courses/{courseId}/attainment/matrix")
    public AttainmentMatrixResponse matrix(@PathVariable Long courseId, @AuthenticationPrincipal UserPrincipal user) {
        return attainmentService.matrix(courseId, user);
    }

    @GetMapping("/courses/{courseId}/students/{studentId}/progress")
    public StudentProgressResponse studentProgress(@PathVariable Long courseId, @PathVariable Long studentId,
                                                   @AuthenticationPrincipal UserPrincipal user) {
        return attainmentService.studentProgress(courseId, studentId, user);
    }

    @GetMapping("/teacher/dashboard")
    public TeacherDashboardResponse dashboard(@AuthenticationPrincipal UserPrincipal user) {
        return attainmentService.teacherDashboard(user);
    }
}
