package com.fsad.outcometrack.dto.outcome;

import com.fsad.outcometrack.entity.enums.BloomLevel;

public record OutcomeResponse(Long id, Long courseId, String code, String title, String description, BloomLevel bloomLevel) {
}
