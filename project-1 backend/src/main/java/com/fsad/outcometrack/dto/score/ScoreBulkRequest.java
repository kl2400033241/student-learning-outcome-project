package com.fsad.outcometrack.dto.score;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ScoreBulkRequest(@NotEmpty List<@Valid ScoreEntryRequest> scores) {
}
