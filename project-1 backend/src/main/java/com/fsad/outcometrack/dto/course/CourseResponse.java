package com.fsad.outcometrack.dto.course;

import java.math.BigDecimal;

public record CourseResponse(
        Long id,
        String code,
        String title,
        String description,
        String semester,
        Integer credits,
        BigDecimal attainmentThreshold,
        BigDecimal targetAttainment,
        Long teacherId,
        String teacherName,
        int outcomeCount,
        int assessmentCount,
        int studentCount) {
}
