package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.attainment.AssessmentScoreDto;
import com.fsad.outcometrack.dto.attainment.AttainmentMatrixResponse;
import com.fsad.outcometrack.dto.attainment.CourseAttainmentResponse;
import com.fsad.outcometrack.dto.attainment.OutcomeAttainmentDto;
import com.fsad.outcometrack.dto.attainment.OutcomeStatus;
import com.fsad.outcometrack.dto.attainment.StudentDashboardResponse;
import com.fsad.outcometrack.dto.attainment.StudentOutcomeDto;
import com.fsad.outcometrack.dto.attainment.StudentProgressResponse;
import com.fsad.outcometrack.dto.attainment.TeacherDashboardResponse;
import com.fsad.outcometrack.dto.attainment.WeakAreaDto;
import com.fsad.outcometrack.entity.Assessment;
import com.fsad.outcometrack.entity.AssessmentOutcome;
import com.fsad.outcometrack.entity.Course;
import com.fsad.outcometrack.entity.Enrollment;
import com.fsad.outcometrack.entity.LearningOutcome;
import com.fsad.outcometrack.entity.Score;
import com.fsad.outcometrack.entity.User;
import com.fsad.outcometrack.exception.ForbiddenException;
import com.fsad.outcometrack.exception.ResourceNotFoundException;
import com.fsad.outcometrack.repository.AssessmentOutcomeRepository;
import com.fsad.outcometrack.repository.AssessmentRepository;
import com.fsad.outcometrack.repository.CourseRepository;
import com.fsad.outcometrack.repository.EnrollmentRepository;
import com.fsad.outcometrack.repository.LearningOutcomeRepository;
import com.fsad.outcometrack.repository.ScoreRepository;
import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.RecommendationService.AssessmentResult;
import com.fsad.outcometrack.service.calc.AttainmentCalculator;
import com.fsad.outcometrack.service.calc.AttainmentCalculator.AssessmentInfo;
import com.fsad.outcometrack.service.calc.AttainmentCalculator.ClassOutcomeStats;
import com.fsad.outcometrack.service.calc.AttainmentCalculator.MappingInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Loads a course's outcomes, assessments, mappings, roster and scores in five queries, then hands the numbers to
 * {@link AttainmentCalculator}. All metrics are computed on read, so they always reflect the latest scores.
 */
@Service
@Transactional(readOnly = true)
public class AttainmentService {

    private static final int TOP_WEAK = 5;

    private final CourseRepository courseRepository;
    private final LearningOutcomeRepository outcomeRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentOutcomeRepository mappingRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ScoreRepository scoreRepository;
    private final RecommendationService recommendationService;
    private final CourseAccessGuard guard;
    private final double level2;
    private final double level1;

    public AttainmentService(CourseRepository courseRepository, LearningOutcomeRepository outcomeRepository,
                             AssessmentRepository assessmentRepository, AssessmentOutcomeRepository mappingRepository,
                             EnrollmentRepository enrollmentRepository, ScoreRepository scoreRepository,
                             RecommendationService recommendationService, CourseAccessGuard guard,
                             @Value("${app.attainment.level2:60}") double level2,
                             @Value("${app.attainment.level1:50}") double level1) {
        this.courseRepository = courseRepository;
        this.outcomeRepository = outcomeRepository;
        this.assessmentRepository = assessmentRepository;
        this.mappingRepository = mappingRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.scoreRepository = scoreRepository;
        this.recommendationService = recommendationService;
        this.guard = guard;
        this.level2 = level2;
        this.level1 = level1;
    }

    // ---------------------------------------------------------------- public API

    public CourseAttainmentResponse courseAttainment(Long courseId, UserPrincipal user) {
        return computeCourse(load(guard.requireManageable(courseId, user)));
    }

    public AttainmentMatrixResponse matrix(Long courseId, UserPrincipal user) {
        Snapshot s = load(guard.requireManageable(courseId, user));
        var outcomes = s.outcomes.stream()
                .map(o -> new AttainmentMatrixResponse.OutcomeRef(o.getId(), o.getCode(), o.getTitle())).toList();
        var rows = s.students.stream().map(st -> {
            Map<Long, Double> att = s.attainment.get(st.getId());
            Double overall = AttainmentCalculator.mean(att.values());
            return new AttainmentMatrixResponse.Row(st.getId(), st.getFullName(), att, overall, isAtRisk(s, att));
        }).toList();
        return new AttainmentMatrixResponse(s.course.getAttainmentThreshold(), outcomes, rows);
    }

    /** Teacher/admin view of any enrolled student, or a student's view of themselves. */
    public StudentProgressResponse studentProgress(Long courseId, Long studentId, UserPrincipal user) {
        Course course;
        if (user.isStudent()) {
            if (!user.getId().equals(studentId)) {
                throw new ForbiddenException("Students can only view their own progress");
            }
            course = guard.requireViewable(courseId, user);
        } else {
            course = guard.requireManageable(courseId, user);
        }
        Snapshot s = load(course);
        User student = s.students.stream().filter(st -> st.getId().equals(studentId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Enrolled student", studentId));
        return buildProgress(s, student);
    }

    public StudentDashboardResponse studentDashboard(UserPrincipal user) {
        List<StudentDashboardResponse.CourseSummary> summaries = new ArrayList<>();
        List<WeakAreaDto> allWeak = new ArrayList<>();
        List<Double> overalls = new ArrayList<>();
        int attained = 0;
        int total = 0;
        for (Course course : courseRepository.findByStudentId(user.getId())) {
            Snapshot s = load(course);
            User me = s.students.stream().filter(st -> st.getId().equals(user.getId())).findFirst().orElseThrow();
            StudentProgressResponse p = buildProgress(s, me);
            summaries.add(new StudentDashboardResponse.CourseSummary(course.getId(), course.getCode(), course.getTitle(),
                    course.getTeacher().getFullName(), p.overallAttainment(), p.weightedScore(), p.completionPercent(),
                    p.outcomesAttained(), p.outcomesTotal(), p.weakAreas().size()));
            allWeak.addAll(p.weakAreas());
            overalls.add(p.overallAttainment());
            attained += p.outcomesAttained();
            total += p.outcomesTotal();
        }
        List<WeakAreaDto> top = allWeak.stream()
                .sorted(Comparator.comparing(WeakAreaDto::gap).reversed()).limit(TOP_WEAK).toList();
        return new StudentDashboardResponse(summaries.size(), AttainmentCalculator.mean(overalls), attained, total,
                summaries, top);
    }

    public TeacherDashboardResponse teacherDashboard(UserPrincipal user) {
        List<Course> courses = user.isAdmin() ? courseRepository.findAllWithTeacher()
                : courseRepository.findByTeacherId(user.getId());
        List<TeacherDashboardResponse.CourseSummary> summaries = new ArrayList<>();
        List<TeacherDashboardResponse.WeakOutcome> weak = new ArrayList<>();
        int met = 0;
        int totalOutcomes = 0;
        int atRisk = 0;
        for (Course course : courses) {
            CourseAttainmentResponse c = computeCourse(load(course));
            summaries.add(new TeacherDashboardResponse.CourseSummary(course.getId(), course.getCode(), course.getTitle(),
                    c.enrolledStudents(), c.overallAttainmentPercent(), c.outcomesMet(), c.outcomesTotal(), c.atRiskStudents()));
            met += c.outcomesMet();
            totalOutcomes += c.outcomesTotal();
            atRisk += c.atRiskStudents();
            for (OutcomeAttainmentDto o : c.outcomes()) {
                if (o.classAttainmentPercent() != null && !o.met()) {
                    weak.add(new TeacherDashboardResponse.WeakOutcome(course.getId(), course.getCode(), o.outcomeId(),
                            o.code(), o.title(), o.classAttainmentPercent()));
                }
            }
        }
        List<Long> ids = courses.stream().map(Course::getId).toList();
        long students = ids.isEmpty() ? 0 : enrollmentRepository.countDistinctStudents(ids);
        long assessments = ids.isEmpty() ? 0 : assessmentRepository.countByCourseIds(ids);
        Double metPercent = totalOutcomes == 0 ? null : AttainmentCalculator.round(met * 100.0 / totalOutcomes);
        List<TeacherDashboardResponse.WeakOutcome> weakest = weak.stream()
                .sorted(Comparator.comparing(TeacherDashboardResponse.WeakOutcome::classAttainmentPercent))
                .limit(TOP_WEAK).toList();
        return new TeacherDashboardResponse(courses.size(), students, assessments, metPercent, atRisk, summaries, weakest);
    }

    // ---------------------------------------------------------------- computation

    private CourseAttainmentResponse computeCourse(Snapshot s) {
        double threshold = s.threshold();
        double target = s.course.getTargetAttainment().doubleValue();
        List<OutcomeAttainmentDto> outcomeDtos = new ArrayList<>();
        for (LearningOutcome o : s.outcomes) {
            ClassOutcomeStats stats = s.classStats.get(o.getId());
            int level = AttainmentCalculator.level(stats.attainmentPercent(), target, level2, level1);
            int mapped = (int) s.mappings.stream().filter(m -> m.outcomeId() == o.getId()).count();
            outcomeDtos.add(new OutcomeAttainmentDto(o.getId(), o.getCode(), o.getTitle(), o.getBloomLevel(), mapped,
                    stats.assessed(), stats.attained(), stats.attainmentPercent(), stats.averageScore(), level, level == 3));
        }
        Double overall = AttainmentCalculator.mean(outcomeDtos.stream().map(OutcomeAttainmentDto::classAttainmentPercent).toList());
        int met = (int) outcomeDtos.stream().filter(OutcomeAttainmentDto::met).count();
        int atRisk = (int) s.students.stream().filter(st -> isAtRisk(s, s.attainment.get(st.getId()))).count();
        return new CourseAttainmentResponse(s.course.getId(), s.course.getCode(), s.course.getTitle(),
                s.course.getAttainmentThreshold(), s.course.getTargetAttainment(), s.students.size(),
                s.assessments.size(), overall, met, outcomeDtos.size(), atRisk, outcomeDtos);
    }

    private StudentProgressResponse buildProgress(Snapshot s, User student) {
        double threshold = s.threshold();
        Map<Long, Double> att = s.attainment.get(student.getId());
        Map<Long, Double> marks = s.marks.getOrDefault(student.getId(), Map.of());
        Map<Long, Score> scores = s.scores.getOrDefault(student.getId(), Map.of());

        List<StudentOutcomeDto> outcomes = new ArrayList<>();
        List<WeakAreaDto> weakAreas = new ArrayList<>();
        int attainedCount = 0;
        for (LearningOutcome o : s.outcomes) {
            Double a = att.get(o.getId());
            OutcomeStatus status = AttainmentCalculator.status(a, threshold);
            if (status.isAttained()) {
                attainedCount++;
            }
            outcomes.add(new StudentOutcomeDto(o.getId(), o.getCode(), o.getTitle(), o.getBloomLevel(), a, status,
                    s.classStats.get(o.getId()).averageScore()));
            if (status.isWeak()) {
                List<AssessmentResult> results = s.mappings.stream()
                        .filter(m -> m.outcomeId() == o.getId() && marks.containsKey(m.assessmentId()))
                        .map(m -> new AssessmentResult(s.assessmentById.get(m.assessmentId()).getTitle(),
                                AttainmentCalculator.percentage(marks.get(m.assessmentId()), s.infos.get(m.assessmentId()).maxMarks())))
                        .sorted(Comparator.comparingDouble(AssessmentResult::percentage))
                        .toList();
                weakAreas.add(recommendationService.buildWeakArea(s.course, o, a, status, results));
            }
        }
        weakAreas.sort(Comparator.comparing(WeakAreaDto::gap).reversed());

        List<AssessmentScoreDto> assessmentDtos = s.assessments.stream().map(a -> {
            Score sc = scores.get(a.getId());
            Double pct = sc == null ? null : AttainmentCalculator.percentage(sc.getMarksObtained().doubleValue(), a.getMaxMarks().doubleValue());
            return new AssessmentScoreDto(a.getId(), a.getTitle(), a.getType(), a.getConductedOn(), a.getMaxMarks(),
                    a.getWeightage(), sc == null ? null : sc.getMarksObtained(), pct, s.assessmentClassAverage.get(a.getId()),
                    sc == null ? null : sc.getRemarks(), s.outcomeCodesByAssessment.getOrDefault(a.getId(), List.of()));
        }).toList();

        int graded = (int) s.assessments.stream().filter(a -> marks.containsKey(a.getId())).count();
        int totalAssessments = s.assessments.size();
        Double completion = totalAssessments == 0 ? null : AttainmentCalculator.round(graded * 100.0 / totalAssessments);
        Double overall = AttainmentCalculator.mean(att.values());

        return new StudentProgressResponse(s.course.getId(), s.course.getCode(), s.course.getTitle(),
                s.course.getTeacher().getFullName(), student.getId(), student.getFullName(),
                s.course.getAttainmentThreshold(), overall,
                AttainmentCalculator.weightedCourseScore(marks, s.infos.values()), completion, graded, totalAssessments,
                attainedCount, s.outcomes.size(), isAtRisk(s, att), outcomes, assessmentDtos, weakAreas);
    }

    private boolean isAtRisk(Snapshot s, Map<Long, Double> attainment) {
        double threshold = s.threshold();
        long critical = attainment.values().stream()
                .filter(a -> AttainmentCalculator.status(a, threshold) == OutcomeStatus.CRITICAL).count();
        return AttainmentCalculator.atRisk(AttainmentCalculator.mean(attainment.values()), threshold, critical);
    }

    // ---------------------------------------------------------------- data loading

    private Snapshot load(Course course) {
        Long courseId = course.getId();
        List<LearningOutcome> outcomes = outcomeRepository.findByCourseIdOrderByCodeAsc(courseId);
        List<Assessment> assessments = assessmentRepository.findByCourseIdOrdered(courseId);
        List<AssessmentOutcome> mappingEntities = mappingRepository.findByCourseId(courseId);
        List<User> students = enrollmentRepository.findByCourseIdWithStudent(courseId).stream()
                .map(Enrollment::getStudent).toList();
        List<Score> scoreEntities = scoreRepository.findByCourseId(courseId);

        Map<Long, Assessment> assessmentById = assessments.stream()
                .collect(Collectors.toMap(Assessment::getId, Function.identity()));
        Map<Long, AssessmentInfo> infos = new LinkedHashMap<>();
        for (Assessment a : assessments) {
            infos.put(a.getId(), new AssessmentInfo(a.getId(), a.getMaxMarks().doubleValue(), a.getWeightage().doubleValue()));
        }
        List<MappingInfo> mappings = mappingEntities.stream()
                .map(m -> new MappingInfo(m.getAssessment().getId(), m.getLearningOutcome().getId(), m.getWeight().doubleValue()))
                .toList();
        Map<Long, List<String>> codesByAssessment = mappingEntities.stream()
                .collect(Collectors.groupingBy(m -> m.getAssessment().getId(),
                        Collectors.mapping(m -> m.getLearningOutcome().getCode(),
                                Collectors.collectingAndThen(Collectors.toList(), l -> l.stream().sorted().toList()))));

        Map<Long, Map<Long, Double>> marks = new HashMap<>();
        Map<Long, Map<Long, Score>> scores = new HashMap<>();
        Map<Long, List<Double>> pctByAssessment = new HashMap<>();
        for (Score sc : scoreEntities) {
            Long sid = sc.getStudent().getId();
            Long aid = sc.getAssessment().getId();
            double m = sc.getMarksObtained().doubleValue();
            marks.computeIfAbsent(sid, k -> new HashMap<>()).put(aid, m);
            scores.computeIfAbsent(sid, k -> new HashMap<>()).put(aid, sc);
            pctByAssessment.computeIfAbsent(aid, k -> new ArrayList<>()).add(AttainmentCalculator.percentage(m, infos.get(aid).maxMarks()));
        }
        Map<Long, Double> assessmentClassAverage = new HashMap<>();
        pctByAssessment.forEach((aid, list) -> assessmentClassAverage.put(aid, AttainmentCalculator.mean(list)));

        List<Long> outcomeIds = outcomes.stream().map(LearningOutcome::getId).toList();
        Map<Long, Map<Long, Double>> attainment = new HashMap<>();
        for (User st : students) {
            attainment.put(st.getId(), AttainmentCalculator.studentOutcomeAttainment(
                    marks.getOrDefault(st.getId(), Map.of()), infos, mappings, outcomeIds));
        }

        double threshold = course.getAttainmentThreshold().doubleValue();
        Map<Long, ClassOutcomeStats> classStats = new HashMap<>();
        for (Long oid : outcomeIds) {
            List<Double> values = attainment.values().stream().map(m -> m.get(oid)).filter(Objects::nonNull).toList();
            classStats.put(oid, AttainmentCalculator.classOutcome(values, threshold));
        }

        return new Snapshot(course, outcomes, assessments, assessmentById, infos, mappings, codesByAssessment, students,
                marks, scores, assessmentClassAverage, attainment, classStats);
    }

    /** Everything needed to compute a course's metrics, loaded once per request. */
    private record Snapshot(
            Course course,
            List<LearningOutcome> outcomes,
            List<Assessment> assessments,
            Map<Long, Assessment> assessmentById,
            Map<Long, AssessmentInfo> infos,
            List<MappingInfo> mappings,
            Map<Long, List<String>> outcomeCodesByAssessment,
            List<User> students,
            Map<Long, Map<Long, Double>> marks,
            Map<Long, Map<Long, Score>> scores,
            Map<Long, Double> assessmentClassAverage,
            Map<Long, Map<Long, Double>> attainment,
            Map<Long, ClassOutcomeStats> classStats) {

        double threshold() {
            return course.getAttainmentThreshold().doubleValue();
        }
    }
}
