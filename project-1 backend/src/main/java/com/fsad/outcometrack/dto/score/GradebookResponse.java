package com.fsad.outcometrack.dto.score;

import com.fsad.outcometrack.entity.enums.AssessmentType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Students × assessments grid. {@code marks} maps assessmentId → marks (absent = not graded). */
public record GradebookResponse(List<Column> assessments, List<Row> rows) {

    public record Column(Long assessmentId, String title, AssessmentType type, BigDecimal maxMarks, BigDecimal weightage) {
    }

    public record Row(Long studentId, String studentName, String email, Map<Long, BigDecimal> marks, Double weightedScore) {
    }
}
