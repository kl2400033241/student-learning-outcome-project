package com.fsad.outcometrack.dto.attainment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Student × outcome heatmap. {@code attainment} maps outcomeId → % (null = not assessed). */
public record AttainmentMatrixResponse(
        BigDecimal attainmentThreshold,
        List<OutcomeRef> outcomes,
        List<Row> rows) {

    public record OutcomeRef(Long outcomeId, String code, String title) {
    }

    public record Row(Long studentId, String studentName, Map<Long, Double> attainment, Double overall, boolean atRisk) {
    }
}
