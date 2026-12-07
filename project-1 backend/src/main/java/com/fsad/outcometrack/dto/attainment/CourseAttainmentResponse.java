package com.fsad.outcometrack.dto.attainment;

import java.math.BigDecimal;
import java.util.List;

public record CourseAttainmentResponse(
        Long courseId,
        String courseCode,
        String courseTitle,
        BigDecimal attainmentThreshold,
        BigDecimal targetAttainment,
        int enrolledStudents,
        int totalAssessments,
        Double overallAttainmentPercent,
        int outcomesMet,
        int outcomesTotal,
        int atRiskStudents,
        List<OutcomeAttainmentDto> outcomes) {
}
