package com.fsad.outcometrack.dto.attainment;

import com.fsad.outcometrack.entity.enums.BloomLevel;

public record StudentOutcomeDto(
        Long outcomeId,
        String code,
        String title,
        BloomLevel bloomLevel,
        Double attainment,
        OutcomeStatus status,
        Double classAverage) {
}
