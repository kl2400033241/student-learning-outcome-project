package com.fsad.outcometrack.dto.assessment;

import java.math.BigDecimal;

public record OutcomeMappingResponse(Long outcomeId, String outcomeCode, BigDecimal weight) {
}
