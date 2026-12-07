package com.fsad.outcometrack.dto.attainment;

import java.util.List;

public record TeacherDashboardResponse(
        int totalCourses,
        long totalStudents,
        long totalAssessments,
        Double outcomesMetPercent,
        int atRiskStudents,
        List<CourseSummary> courses,
        List<WeakOutcome> weakestOutcomes) {

    public record CourseSummary(
            Long courseId,
            String code,
            String title,
            int students,
            Double overallAttainment,
            int outcomesMet,
            int outcomesTotal,
            int atRiskStudents) {
    }

    public record WeakOutcome(
            Long courseId,
            String courseCode,
            Long outcomeId,
            String outcomeCode,
            String outcomeTitle,
            Double classAttainmentPercent) {
    }
}
