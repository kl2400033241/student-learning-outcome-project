package com.fsad.outcometrack.dto.attainment;

import java.math.BigDecimal;
import java.util.List;

public record StudentProgressResponse(
        Long courseId,
        String courseCode,
        String courseTitle,
        String teacherName,
        Long studentId,
        String studentName,
        BigDecimal attainmentThreshold,
        Double overallAttainment,
        Double weightedScore,
        Double completionPercent,
        int gradedAssessments,
        int totalAssessments,
        int outcomesAttained,
        int outcomesTotal,
        boolean atRisk,
        List<StudentOutcomeDto> outcomes,
        List<AssessmentScoreDto> assessments,
        List<WeakAreaDto> weakAreas) {
}
