package com.fsad.outcometrack.controller;

import com.fsad.outcometrack.dto.score.GradebookResponse;
import com.fsad.outcometrack.dto.score.ScoreBulkRequest;
import com.fsad.outcometrack.dto.score.ScoreResponse;
import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.ScoreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @GetMapping("/assessments/{assessmentId}/scores")
    public List<ScoreResponse> list(@PathVariable Long assessmentId, @AuthenticationPrincipal UserPrincipal user) {
        return scoreService.list(assessmentId, user);
    }

    /** Bulk create-or-update of scores for one assessment. */
    @PutMapping("/assessments/{assessmentId}/scores")
    public List<ScoreResponse> upsert(@PathVariable Long assessmentId, @Valid @RequestBody ScoreBulkRequest request,
                                      @AuthenticationPrincipal UserPrincipal user) {
        return scoreService.upsert(assessmentId, request.scores(), user);
    }

    @DeleteMapping("/scores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        scoreService.delete(id, user);
    }

    @GetMapping("/courses/{courseId}/gradebook")
    public GradebookResponse gradebook(@PathVariable Long courseId, @AuthenticationPrincipal UserPrincipal user) {
        return scoreService.gradebook(courseId, user);
    }
}
