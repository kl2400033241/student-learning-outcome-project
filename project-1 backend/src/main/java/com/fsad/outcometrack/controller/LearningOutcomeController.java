package com.fsad.outcometrack.controller;

import com.fsad.outcometrack.dto.outcome.OutcomeRequest;
import com.fsad.outcometrack.dto.outcome.OutcomeResponse;
import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.LearningOutcomeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
public class LearningOutcomeController {

    private final LearningOutcomeService outcomeService;

    public LearningOutcomeController(LearningOutcomeService outcomeService) {
        this.outcomeService = outcomeService;
    }

    @GetMapping("/courses/{courseId}/outcomes")
    public List<OutcomeResponse> list(@PathVariable Long courseId, @AuthenticationPrincipal UserPrincipal user) {
        return outcomeService.list(courseId, user);
    }

    @PostMapping("/courses/{courseId}/outcomes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public OutcomeResponse create(@PathVariable Long courseId, @Valid @RequestBody OutcomeRequest request,
                                  @AuthenticationPrincipal UserPrincipal user) {
        return outcomeService.create(courseId, request, user);
    }

    @PutMapping("/outcomes/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public OutcomeResponse update(@PathVariable Long id, @Valid @RequestBody OutcomeRequest request,
                                  @AuthenticationPrincipal UserPrincipal user) {
        return outcomeService.update(id, request, user);
    }

    @DeleteMapping("/outcomes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        outcomeService.delete(id, user);
    }
}
