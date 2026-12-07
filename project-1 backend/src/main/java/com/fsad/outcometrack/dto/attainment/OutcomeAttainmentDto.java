package com.fsad.outcometrack.dto.attainment;

import com.fsad.outcometrack.entity.enums.BloomLevel;

/** Class-level attainment of one learning outcome. Percentages are 0–100; null means nobody has been assessed yet. */
public record OutcomeAttainmentDto(
        Long outcomeId,
        String code,
        String title,
        BloomLevel bloomLevel,
        int mappedAssessments,
        int assessedStudents,
        int attainedStudents,
        Double classAttainmentPercent,
        Double averageScore,
        int level,
        boolean met) {
}
