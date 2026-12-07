package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.outcome.OutcomeRequest;
import com.fsad.outcometrack.dto.outcome.OutcomeResponse;
import com.fsad.outcometrack.entity.Course;
import com.fsad.outcometrack.entity.LearningOutcome;
import com.fsad.outcometrack.exception.DuplicateResourceException;
import com.fsad.outcometrack.mapper.DtoMapper;
import com.fsad.outcometrack.repository.LearningOutcomeRepository;
import com.fsad.outcometrack.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LearningOutcomeService {

    private final LearningOutcomeRepository outcomeRepository;
    private final CourseAccessGuard guard;

    public LearningOutcomeService(LearningOutcomeRepository outcomeRepository, CourseAccessGuard guard) {
        this.outcomeRepository = outcomeRepository;
        this.guard = guard;
    }

    @Transactional(readOnly = true)
    public List<OutcomeResponse> list(Long courseId, UserPrincipal user) {
        guard.requireViewable(courseId, user);
        return outcomeRepository.findByCourseIdOrderByCodeAsc(courseId).stream().map(DtoMapper::toOutcome).toList();
    }

    @Transactional
    public OutcomeResponse create(Long courseId, OutcomeRequest request, UserPrincipal user) {
        Course course = guard.requireManageable(courseId, user);
        String code = request.code().trim().toUpperCase();
        if (outcomeRepository.existsByCourseIdAndCodeIgnoreCase(courseId, code)) {
            throw new DuplicateResourceException("Outcome " + code + " already exists in this course");
        }
        LearningOutcome outcome = new LearningOutcome();
        outcome.setCourse(course);
        outcome.setCode(code);
        apply(outcome, request);
        return DtoMapper.toOutcome(outcomeRepository.save(outcome));
    }

    @Transactional
    public OutcomeResponse update(Long id, OutcomeRequest request, UserPrincipal user) {
        LearningOutcome outcome = guard.requireManageableOutcome(id, user);
        String code = request.code().trim().toUpperCase();
        if (!outcome.getCode().equalsIgnoreCase(code)
                && outcomeRepository.existsByCourseIdAndCodeIgnoreCase(outcome.getCourse().getId(), code)) {
            throw new DuplicateResourceException("Outcome " + code + " already exists in this course");
        }
        outcome.setCode(code);
        apply(outcome, request);
        return DtoMapper.toOutcome(outcome);
    }

    @Transactional
    public void delete(Long id, UserPrincipal user) {
        LearningOutcome outcome = guard.requireManageableOutcome(id, user);
        outcome.getCourse().getOutcomes().remove(outcome);
        outcomeRepository.delete(outcome);
    }

    private void apply(LearningOutcome outcome, OutcomeRequest r) {
        outcome.setTitle(r.title().trim());
        outcome.setDescription(r.description());
        outcome.setBloomLevel(r.bloomLevel());
    }
}
