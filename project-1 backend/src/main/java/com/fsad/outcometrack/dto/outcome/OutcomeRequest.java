package com.fsad.outcometrack.dto.outcome;

import com.fsad.outcometrack.entity.enums.BloomLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OutcomeRequest(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @NotNull BloomLevel bloomLevel) {
}
