package com.fsad.outcometrack.controller;

import com.fsad.outcometrack.dto.attainment.StudentDashboardResponse;
import com.fsad.outcometrack.dto.attainment.StudentProgressResponse;
import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.AttainmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints a student uses to see their own progress. */
@RestController
@RequestMapping("/api/me")
@PreAuthorize("hasRole('STUDENT')")
public class StudentPortalController {

    private final AttainmentService attainmentService;

    public StudentPortalController(AttainmentService attainmentService) {
        this.attainmentService = attainmentService;
    }

    @GetMapping("/dashboard")
    public StudentDashboardResponse dashboard(@AuthenticationPrincipal UserPrincipal user) {
        return attainmentService.studentDashboard(user);
    }

    @GetMapping("/courses/{courseId}/progress")
    public StudentProgressResponse progress(@PathVariable Long courseId, @AuthenticationPrincipal UserPrincipal user) {
        return attainmentService.studentProgress(courseId, user.getId(), user);
    }
}
