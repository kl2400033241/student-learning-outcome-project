package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.assessment.AssessmentRequest;
import com.fsad.outcometrack.dto.assessment.AssessmentResponse;
import com.fsad.outcometrack.dto.assessment.OutcomeMappingRequest;
import com.fsad.outcometrack.entity.Assessment;
import com.fsad.outcometrack.entity.AssessmentOutcome;
import com.fsad.outcometrack.entity.Course;
import com.fsad.outcometrack.entity.LearningOutcome;
import com.fsad.outcometrack.exception.BadRequestException;
import com.fsad.outcometrack.mapper.DtoMapper;
import com.fsad.outcometrack.repository.AssessmentRepository;
import com.fsad.outcometrack.repository.LearningOutcomeRepository;
import com.fsad.outcometrack.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final LearningOutcomeRepository outcomeRepository;
    private final CourseAccessGuard guard;

    public AssessmentService(AssessmentRepository assessmentRepository, LearningOutcomeRepository outcomeRepository,
                             CourseAccessGuard guard) {
        this.assessmentRepository = assessmentRepository;
        this.outcomeRepository = outcomeRepository;
        this.guard = guard;
    }

    @Transactional(readOnly = true)
    public List<AssessmentResponse> list(Long courseId, UserPrincipal user) {
        guard.requireViewable(courseId, user);
        return assessmentRepository.findByCourseIdOrdered(courseId).stream().map(DtoMapper::toAssessment).toList();
    }

    @Transactional(readOnly = true)
    public AssessmentResponse get(Long id, UserPrincipal user) {
        return DtoMapper.toAssessment(guard.requireViewableAssessment(id, user));
    }

    @Transactional
    public AssessmentResponse create(Long courseId, AssessmentRequest request, UserPrincipal user) {
        Course course = guard.requireManageable(courseId, user);
        Assessment assessment = new Assessment();
        assessment.setCourse(course);
        apply(assessment, request);
        assessment = assessmentRepository.save(assessment);
        if (request.outcomes() != null) {
            replaceMappings(assessment, request.outcomes());
        }
        return DtoMapper.toAssessment(assessment);
    }

    @Transactional
    public AssessmentResponse update(Long id, AssessmentRequest request, UserPrincipal user) {
        Assessment assessment = guard.requireManageableAssessment(id, user);
        BigDecimal newMax = request.maxMarks();
        boolean exceeds = assessment.getScores().stream().anyMatch(s -> s.getMarksObtained().compareTo(newMax) > 0);
        if (exceeds) {
            throw new BadRequestException("Some recorded scores are higher than the new maximum marks");
        }
        apply(assessment, request);
        if (request.outcomes() != null) {
            replaceMappings(assessment, request.outcomes());
        }
        return DtoMapper.toAssessment(assessment);
    }

    @Transactional
    public AssessmentResponse updateMappings(Long id, List<OutcomeMappingRequest> mappings, UserPrincipal user) {
        Assessment assessment = guard.requireManageableAssessment(id, user);
        replaceMappings(assessment, mappings);
        return DtoMapper.toAssessment(assessment);
    }

    @Transactional
    public void delete(Long id, UserPrincipal user) {
        Assessment assessment = guard.requireManageableAssessment(id, user);
        assessment.getCourse().getAssessments().remove(assessment);
        assessmentRepository.delete(assessment);
    }

    private void apply(Assessment a, AssessmentRequest r) {
        a.setTitle(r.title().trim());
        a.setType(r.type());
        a.setMaxMarks(r.maxMarks());
        a.setWeightage(r.weightage());
        a.setConductedOn(r.conductedOn());
    }

    /** Replaces the outcome mapping set; every outcome must belong to the assessment's course. */
    private void replaceMappings(Assessment assessment, List<OutcomeMappingRequest> requested) {
        Set<Long> seen = new HashSet<>();
        for (OutcomeMappingRequest m : requested) {
            if (!seen.add(m.outcomeId())) {
                throw new BadRequestException("Outcome " + m.outcomeId() + " is mapped more than once");
            }
        }
        Map<Long, LearningOutcome> courseOutcomes = outcomeRepository
                .findByCourseIdOrderByCodeAsc(assessment.getCourse().getId()).stream()
                .collect(Collectors.toMap(LearningOutcome::getId, Function.identity()));

        // Update in place where possible so unique (assessment, outcome) rows are not deleted and re-inserted in one flush.
        Map<Long, OutcomeMappingRequest> byOutcome = requested.stream()
                .collect(Collectors.toMap(OutcomeMappingRequest::outcomeId, Function.identity()));
        assessment.getOutcomeMappings().removeIf(existing -> !byOutcome.containsKey(existing.getLearningOutcome().getId()));
        for (AssessmentOutcome existing : assessment.getOutcomeMappings()) {
            existing.setWeight(byOutcome.remove(existing.getLearningOutcome().getId()).weight());
        }
        for (OutcomeMappingRequest m : byOutcome.values()) {
            LearningOutcome outcome = courseOutcomes.get(m.outcomeId());
            if (outcome == null) {
                throw new BadRequestException("Outcome " + m.outcomeId() + " does not belong to this course");
            }
            assessment.getOutcomeMappings().add(new AssessmentOutcome(assessment, outcome, m.weight()));
        }
    }
}
