package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.attainment.OutcomeStatus;
import com.fsad.outcometrack.dto.attainment.WeakAreaDto;
import com.fsad.outcometrack.entity.Course;
import com.fsad.outcometrack.entity.LearningOutcome;
import com.fsad.outcometrack.entity.enums.BloomLevel;
import com.fsad.outcometrack.service.calc.AttainmentCalculator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Rule-based study recommendations for an outcome a student has not yet attained. */
@Service
public class RecommendationService {

    /** An assessment that measured the outcome, with the student's percentage on it. */
    public record AssessmentResult(String title, double percentage) {
    }

    /**
     * @param lowestResults graded assessments mapped to this outcome, lowest percentage first
     */
    public WeakAreaDto buildWeakArea(Course course, LearningOutcome outcome, double attainment, OutcomeStatus severity,
                                     List<AssessmentResult> lowestResults) {
        double threshold = course.getAttainmentThreshold().doubleValue();
        double gap = AttainmentCalculator.round(threshold - attainment);
        String thresholdText = format(threshold);

        List<String> revisit = lowestResults.stream().limit(2)
                .map(r -> r.title() + " (" + format(r.percentage()) + "%)")
                .toList();

        List<String> recs = new ArrayList<>();
        recs.add(bloomAction(outcome.getBloomLevel(), outcome.getCode()));
        if (!lowestResults.isEmpty()) {
            recs.add("Go back over your feedback on " + lowestResults.get(0).title()
                    + " and redo the questions where you lost marks.");
        }
        if (severity == OutcomeStatus.CRITICAL) {
            recs.add("Book time with " + course.getTeacher().getFullName() + ": this outcome is " + format(gap)
                    + " points below the " + thresholdText + "% threshold.");
        } else {
            recs.add("You are " + format(gap) + " points short of " + thresholdText
                    + "%. Make this a focus before the next assessment.");
        }

        return new WeakAreaDto(course.getId(), course.getCode(), outcome.getId(), outcome.getCode(), outcome.getTitle(),
                outcome.getBloomLevel(), attainment, gap, severity, revisit, recs);
    }

    static String bloomAction(BloomLevel level, String code) {
        return switch (level) {
            case REMEMBER -> "Turn your " + code + " notes into flashcards and quiz yourself on the key terms and definitions.";
            case UNDERSTAND -> "Explain each " + code + " concept in your own words and rework the worked examples.";
            case APPLY -> "Solve extra practice problems that apply " + code + " and check every step against the solutions.";
            case ANALYZE -> "Break down case studies for " + code + ": compare approaches and justify which works best.";
            case EVALUATE -> "Critique sample solutions for " + code + " against clear criteria and write short justifications.";
            case CREATE -> "Build a small project that uses " + code + " end to end and ask for feedback on it.";
        };
    }

    private static String format(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.format(Locale.ROOT, "%.1f", value);
    }
}
