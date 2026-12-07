package com.fsad.outcometrack.service.calc;

import com.fsad.outcometrack.dto.attainment.OutcomeStatus;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Pure attainment math: no Spring, no JPA, so it is trivially unit-testable.
 *
 * <pre>
 * p(s,a)  = marks / maxMarks × 100                         assessment percentage
 * A(s,o)  = Σ w(a,o)·p(s,a) / Σ w(a,o)                    over graded assessments mapped to o
 * attained when A(s,o) ≥ threshold
 * C(o)    = attained students / assessed students × 100    class attainment
 * level   = 3 if C ≥ target, 2 if C ≥ level2, 1 if C ≥ level1, else 0
 * </pre>
 * All percentages are on a 0–100 scale and rounded to 2 decimals. {@code null} means "not assessed yet".
 */
public final class AttainmentCalculator {

    /** Points above the threshold that still count as borderline. */
    public static final double BORDERLINE_MARGIN = 5.0;
    /** Points below the threshold beyond which a gap is critical. */
    public static final double CRITICAL_GAP = 20.0;

    private AttainmentCalculator() {
    }

    public record AssessmentInfo(long id, double maxMarks, double weightage) {
    }

    public record MappingInfo(long assessmentId, long outcomeId, double weight) {
    }

    public record ClassOutcomeStats(int assessed, int attained, Double attainmentPercent, Double averageScore) {
    }

    /** Score as a percentage of max marks, or null if not graded. */
    public static Double percentage(Double marks, double maxMarks) {
        if (marks == null || maxMarks <= 0) {
            return null;
        }
        return round(marks / maxMarks * 100.0);
    }

    /**
     * Attainment of every outcome for one student.
     *
     * @param studentMarks assessmentId → marks obtained (only graded assessments)
     * @param outcomeIds   all outcomes of the course (each one gets an entry, null when not assessed)
     */
    public static Map<Long, Double> studentOutcomeAttainment(Map<Long, Double> studentMarks,
                                                             Map<Long, AssessmentInfo> assessments,
                                                             List<MappingInfo> mappings,
                                                             Collection<Long> outcomeIds) {
        Map<Long, double[]> sums = new HashMap<>(); // outcomeId → [Σ w·p, Σ w]
        for (MappingInfo m : mappings) {
            Double marks = studentMarks.get(m.assessmentId());
            AssessmentInfo a = assessments.get(m.assessmentId());
            if (marks == null || a == null || m.weight() <= 0) {
                continue;
            }
            double pct = marks / a.maxMarks() * 100.0;
            double[] acc = sums.computeIfAbsent(m.outcomeId(), k -> new double[2]);
            acc[0] += m.weight() * pct;
            acc[1] += m.weight();
        }
        Map<Long, Double> result = new HashMap<>();
        for (Long outcomeId : outcomeIds) {
            double[] acc = sums.get(outcomeId);
            result.put(outcomeId, acc == null || acc[1] == 0 ? null : round(acc[0] / acc[1]));
        }
        return result;
    }

    /** Course score weighted by each graded assessment's weightage. Falls back to a plain mean if all weightages are 0. */
    public static Double weightedCourseScore(Map<Long, Double> studentMarks, Collection<AssessmentInfo> assessments) {
        double weighted = 0;
        double totalWeight = 0;
        double plainSum = 0;
        int graded = 0;
        for (AssessmentInfo a : assessments) {
            Double marks = studentMarks.get(a.id());
            if (marks == null) {
                continue;
            }
            double pct = marks / a.maxMarks() * 100.0;
            weighted += a.weightage() * pct;
            totalWeight += a.weightage();
            plainSum += pct;
            graded++;
        }
        if (graded == 0) {
            return null;
        }
        return round(totalWeight > 0 ? weighted / totalWeight : plainSum / graded);
    }

    /** Class statistics for one outcome given each student's attainment (nulls are skipped). */
    public static ClassOutcomeStats classOutcome(Collection<Double> studentAttainments, double threshold) {
        int assessed = 0;
        int attained = 0;
        double sum = 0;
        for (Double a : studentAttainments) {
            if (a == null) {
                continue;
            }
            assessed++;
            sum += a;
            if (a >= threshold) {
                attained++;
            }
        }
        if (assessed == 0) {
            return new ClassOutcomeStats(0, 0, null, null);
        }
        return new ClassOutcomeStats(assessed, attained, round(attained * 100.0 / assessed), round(sum / assessed));
    }

    /** OBE attainment level 0–3 from the % of students who attained an outcome. */
    public static int level(Double classAttainmentPercent, double target, double level2, double level1) {
        if (classAttainmentPercent == null) {
            return 0;
        }
        if (classAttainmentPercent >= target) {
            return 3;
        }
        if (classAttainmentPercent >= level2) {
            return 2;
        }
        if (classAttainmentPercent >= level1) {
            return 1;
        }
        return 0;
    }

    public static OutcomeStatus status(Double attainment, double threshold) {
        if (attainment == null) {
            return OutcomeStatus.NOT_ASSESSED;
        }
        if (attainment >= threshold + BORDERLINE_MARGIN) {
            return OutcomeStatus.ATTAINED;
        }
        if (attainment >= threshold) {
            return OutcomeStatus.BORDERLINE;
        }
        return threshold - attainment > CRITICAL_GAP ? OutcomeStatus.CRITICAL : OutcomeStatus.NEEDS_WORK;
    }

    /** A student is at risk when their mean attainment is below the threshold or they have 2+ critical outcomes. */
    public static boolean atRisk(Double overallAttainment, double threshold, long criticalOutcomes) {
        return (overallAttainment != null && overallAttainment < threshold) || criticalOutcomes >= 2;
    }

    /** Mean of the non-null values, or null when there are none. */
    public static Double mean(Collection<Double> values) {
        List<Double> present = values.stream().filter(Objects::nonNull).toList();
        if (present.isEmpty()) {
            return null;
        }
        return round(present.stream().mapToDouble(Double::doubleValue).sum() / present.size());
    }

    public static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
