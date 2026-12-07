package com.fsad.outcometrack.dto.attainment;

/** Where a single student stands on a single learning outcome. */
public enum OutcomeStatus {
    /** At least threshold + 5. */
    ATTAINED,
    /** At or above the threshold, but by less than 5 points. */
    BORDERLINE,
    /** Below the threshold by up to 20 points. */
    NEEDS_WORK,
    /** More than 20 points below the threshold. */
    CRITICAL,
    /** No graded assessment measures this outcome yet. */
    NOT_ASSESSED;

    public boolean isWeak() {
        return this == NEEDS_WORK || this == CRITICAL;
    }

    public boolean isAttained() {
        return this == ATTAINED || this == BORDERLINE;
    }
}
