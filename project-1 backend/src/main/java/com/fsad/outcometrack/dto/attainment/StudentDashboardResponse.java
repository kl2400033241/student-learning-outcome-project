package com.fsad.outcometrack.dto.attainment;

import java.util.List;

public record StudentDashboardResponse(
        int enrolledCourses,
        Double overallAttainment,
        int outcomesAttained,
        int outcomesTotal,
        List<CourseSummary> courses,
        List<WeakAreaDto> topWeakAreas) {

    public record CourseSummary(
            Long courseId,
            String code,
            String title,
            String teacherName,
            Double overallAttainment,
            Double weightedScore,
            Double completionPercent,
            int outcomesAttained,
            int outcomesTotal,
            int weakAreaCount) {
    }
}
