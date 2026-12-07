package com.fsad.outcometrack.mapper;

import com.fsad.outcometrack.dto.assessment.AssessmentResponse;
import com.fsad.outcometrack.dto.assessment.OutcomeMappingResponse;
import com.fsad.outcometrack.dto.course.CourseResponse;
import com.fsad.outcometrack.dto.course.EnrolledStudentResponse;
import com.fsad.outcometrack.dto.outcome.OutcomeResponse;
import com.fsad.outcometrack.dto.score.ScoreResponse;
import com.fsad.outcometrack.dto.user.UserResponse;
import com.fsad.outcometrack.entity.Assessment;
import com.fsad.outcometrack.entity.Course;
import com.fsad.outcometrack.entity.Enrollment;
import com.fsad.outcometrack.entity.LearningOutcome;
import com.fsad.outcometrack.entity.Score;
import com.fsad.outcometrack.entity.User;
import com.fsad.outcometrack.service.calc.AttainmentCalculator;

import java.util.Comparator;

/** Entity → DTO mapping. Call only inside a service transaction (lazy associations are touched). */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponse toUser(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isActive(), u.getCreatedAt());
    }

    public static CourseResponse toCourse(Course c) {
        return new CourseResponse(c.getId(), c.getCode(), c.getTitle(), c.getDescription(), c.getSemester(),
                c.getCredits(), c.getAttainmentThreshold(), c.getTargetAttainment(),
                c.getTeacher().getId(), c.getTeacher().getFullName(),
                c.getOutcomes().size(), c.getAssessments().size(), c.getEnrollments().size());
    }

    public static EnrolledStudentResponse toEnrolledStudent(Enrollment e) {
        User s = e.getStudent();
        return new EnrolledStudentResponse(s.getId(), s.getFullName(), s.getEmail(), e.getCreatedAt());
    }

    public static OutcomeResponse toOutcome(LearningOutcome o) {
        return new OutcomeResponse(o.getId(), o.getCourse().getId(), o.getCode(), o.getTitle(), o.getDescription(),
                o.getBloomLevel());
    }

    public static AssessmentResponse toAssessment(Assessment a) {
        var mappings = a.getOutcomeMappings().stream()
                .map(m -> new OutcomeMappingResponse(m.getLearningOutcome().getId(), m.getLearningOutcome().getCode(), m.getWeight()))
                .sorted(Comparator.comparing(OutcomeMappingResponse::outcomeCode))
                .toList();
        return new AssessmentResponse(a.getId(), a.getCourse().getId(), a.getTitle(), a.getType(), a.getMaxMarks(),
                a.getWeightage(), a.getConductedOn(), mappings, a.getScores().size());
    }

    public static ScoreResponse toScore(Score s) {
        Double pct = AttainmentCalculator.percentage(s.getMarksObtained().doubleValue(),
                s.getAssessment().getMaxMarks().doubleValue());
        return new ScoreResponse(s.getId(), s.getAssessment().getId(), s.getStudent().getId(), s.getStudent().getFullName(),
                s.getMarksObtained(), pct, s.getRemarks(), s.getGradedAt());
    }
}
