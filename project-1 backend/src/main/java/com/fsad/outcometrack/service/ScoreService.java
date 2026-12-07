package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.score.GradebookResponse;
import com.fsad.outcometrack.dto.score.ScoreEntryRequest;
import com.fsad.outcometrack.dto.score.ScoreResponse;
import com.fsad.outcometrack.entity.Assessment;
import com.fsad.outcometrack.entity.Enrollment;
import com.fsad.outcometrack.entity.Score;
import com.fsad.outcometrack.entity.User;
import com.fsad.outcometrack.exception.BadRequestException;
import com.fsad.outcometrack.exception.ResourceNotFoundException;
import com.fsad.outcometrack.mapper.DtoMapper;
import com.fsad.outcometrack.repository.AssessmentRepository;
import com.fsad.outcometrack.repository.EnrollmentRepository;
import com.fsad.outcometrack.repository.ScoreRepository;
import com.fsad.outcometrack.repository.UserRepository;
import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.calc.AttainmentCalculator;
import com.fsad.outcometrack.service.calc.AttainmentCalculator.AssessmentInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScoreService {

    private final ScoreRepository scoreRepository;
    private final AssessmentRepository assessmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseAccessGuard guard;

    public ScoreService(ScoreRepository scoreRepository, AssessmentRepository assessmentRepository,
                        EnrollmentRepository enrollmentRepository, UserRepository userRepository,
                        CourseAccessGuard guard) {
        this.scoreRepository = scoreRepository;
        this.assessmentRepository = assessmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.guard = guard;
    }

    @Transactional(readOnly = true)
    public List<ScoreResponse> list(Long assessmentId, UserPrincipal user) {
        guard.requireManageableAssessment(assessmentId, user);
        return scoreRepository.findByAssessmentId(assessmentId).stream().map(DtoMapper::toScore).toList();
    }

    /** Creates or updates one score per entry. All entries are validated before anything is written. */
    @Transactional
    public List<ScoreResponse> upsert(Long assessmentId, List<ScoreEntryRequest> entries, UserPrincipal user) {
        Assessment assessment = guard.requireManageableAssessment(assessmentId, user);
        Long courseId = assessment.getCourse().getId();
        Set<Long> enrolled = enrollmentRepository.findByCourseIdWithStudent(courseId).stream()
                .map(e -> e.getStudent().getId()).collect(Collectors.toSet());

        Set<Long> seen = new HashSet<>();
        for (ScoreEntryRequest e : entries) {
            if (!seen.add(e.studentId())) {
                throw new BadRequestException("Student " + e.studentId() + " appears more than once");
            }
            if (!enrolled.contains(e.studentId())) {
                throw new BadRequestException("Student " + e.studentId() + " is not enrolled in this course");
            }
            if (e.marksObtained().compareTo(assessment.getMaxMarks()) > 0) {
                throw new BadRequestException("Marks for student " + e.studentId() + " exceed the maximum of "
                        + assessment.getMaxMarks().stripTrailingZeros().toPlainString());
            }
        }

        Map<Long, Score> existing = scoreRepository.findByAssessmentId(assessmentId).stream()
                .collect(Collectors.toMap(s -> s.getStudent().getId(), Function.identity()));
        User grader = userRepository.getReferenceById(user.getId());
        Instant now = Instant.now();
        for (ScoreEntryRequest e : entries) {
            Score score = existing.get(e.studentId());
            if (score == null) {
                score = new Score();
                score.setAssessment(assessment);
                score.setStudent(userRepository.getReferenceById(e.studentId()));
                assessment.getScores().add(score);
            }
            score.setMarksObtained(e.marksObtained());
            score.setRemarks(e.remarks());
            score.setGradedAt(now);
            score.setGradedBy(grader);
            scoreRepository.save(score);
        }
        return scoreRepository.findByAssessmentId(assessmentId).stream().map(DtoMapper::toScore).toList();
    }

    @Transactional
    public void delete(Long scoreId, UserPrincipal user) {
        Score score = scoreRepository.findById(scoreId).orElseThrow(() -> new ResourceNotFoundException("Score", scoreId));
        Assessment assessment = guard.requireManageableAssessment(score.getAssessment().getId(), user);
        assessment.getScores().remove(score);
        scoreRepository.delete(score);
    }

    /** Students × assessments grid with each student's weighted course score. */
    @Transactional(readOnly = true)
    public GradebookResponse gradebook(Long courseId, UserPrincipal user) {
        guard.requireManageable(courseId, user);
        List<Assessment> assessments = assessmentRepository.findByCourseIdOrdered(courseId);
        List<Enrollment> enrollments = enrollmentRepository.findByCourseIdWithStudent(courseId);

        Map<Long, Map<Long, BigDecimal>> marksByStudent = new HashMap<>();
        for (Score s : scoreRepository.findByCourseId(courseId)) {
            marksByStudent.computeIfAbsent(s.getStudent().getId(), k -> new HashMap<>())
                    .put(s.getAssessment().getId(), s.getMarksObtained());
        }
        List<AssessmentInfo> infos = assessments.stream()
                .map(a -> new AssessmentInfo(a.getId(), a.getMaxMarks().doubleValue(), a.getWeightage().doubleValue()))
                .toList();

        var columns = assessments.stream()
                .map(a -> new GradebookResponse.Column(a.getId(), a.getTitle(), a.getType(), a.getMaxMarks(), a.getWeightage()))
                .toList();
        var rows = enrollments.stream().map(e -> {
            User st = e.getStudent();
            Map<Long, BigDecimal> marks = new LinkedHashMap<>(marksByStudent.getOrDefault(st.getId(), Map.of()));
            Map<Long, Double> asDouble = marks.entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, en -> en.getValue().doubleValue()));
            return new GradebookResponse.Row(st.getId(), st.getFullName(), st.getEmail(), marks,
                    AttainmentCalculator.weightedCourseScore(asDouble, infos));
        }).toList();
        return new GradebookResponse(columns, rows);
    }
}
