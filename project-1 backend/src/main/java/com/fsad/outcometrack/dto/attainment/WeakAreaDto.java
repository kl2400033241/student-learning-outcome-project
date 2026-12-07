package com.fsad.outcometrack.dto.attainment;

import com.fsad.outcometrack.entity.enums.BloomLevel;

import java.util.List;

public record WeakAreaDto(
        Long courseId,
        String courseCode,
        Long outcomeId,
        String outcomeCode,
        String outcomeTitle,
        BloomLevel bloomLevel,
        Double attainment,
        Double gap,
        OutcomeStatus severity,
        List<String> revisitAssessments,
        List<String> recommendations) {
}
