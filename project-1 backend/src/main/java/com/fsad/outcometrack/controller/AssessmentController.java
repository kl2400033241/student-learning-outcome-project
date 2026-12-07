package com.fsad.outcometrack.controller;

import com.fsad.outcometrack.dto.assessment.AssessmentRequest;
import com.fsad.outcometrack.dto.assessment.AssessmentResponse;
import com.fsad.outcometrack.dto.assessment.OutcomeMappingRequest;
import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.AssessmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @GetMapping("/courses/{courseId}/assessments")
    public List<AssessmentResponse> list(@PathVariable Long courseId, @AuthenticationPrincipal UserPrincipal user) {
        return assessmentService.list(courseId, user);
    }

    @PostMapping("/courses/{courseId}/assessments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public AssessmentResponse create(@PathVariable Long courseId, @Valid @RequestBody AssessmentRequest request,
                                     @AuthenticationPrincipal UserPrincipal user) {
        return assessmentService.create(courseId, request, user);
    }

    @GetMapping("/assessments/{id}")
    public AssessmentResponse get(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        return assessmentService.get(id, user);
    }

    @PutMapping("/assessments/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public AssessmentResponse update(@PathVariable Long id, @Valid @RequestBody AssessmentRequest request,
                                     @AuthenticationPrincipal UserPrincipal user) {
        return assessmentService.update(id, request, user);
    }

    /** Replaces the full set of outcome mappings for an assessment. */
    @PutMapping("/assessments/{id}/outcomes")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public AssessmentResponse updateMappings(@PathVariable Long id,
                                             @RequestBody List<@Valid OutcomeMappingRequest> mappings,
                                             @AuthenticationPrincipal UserPrincipal user) {
        return assessmentService.updateMappings(id, mappings, user);
    }

    @DeleteMapping("/assessments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        assessmentService.delete(id, user);
    }
}
