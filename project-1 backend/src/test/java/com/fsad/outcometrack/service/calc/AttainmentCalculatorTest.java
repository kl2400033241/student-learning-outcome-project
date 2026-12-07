package com.fsad.outcometrack.service.calc;

import com.fsad.outcometrack.dto.attainment.OutcomeStatus;
import com.fsad.outcometrack.service.calc.AttainmentCalculator.AssessmentInfo;
import com.fsad.outcometrack.service.calc.AttainmentCalculator.ClassOutcomeStats;
import com.fsad.outcometrack.service.calc.AttainmentCalculator.MappingInfo;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AttainmentCalculatorTest {

    // Quiz (id 1): 20 marks, 10% of grade; Midterm (id 2): 50 marks, 30%; Final (id 3): 100 marks, 60%
    private final Map<Long, AssessmentInfo> assessments = Map.of(
            1L, new AssessmentInfo(1, 20, 10),
            2L, new AssessmentInfo(2, 50, 30),
            3L, new AssessmentInfo(3, 100, 60));

    // LO 10 measured by quiz (w=100) and midterm (w=50); LO 20 by midterm (w=50) and final (w=100); LO 30 unmapped
    private final List<MappingInfo> mappings = List.of(
            new MappingInfo(1, 10, 100),
            new MappingInfo(2, 10, 50),
            new MappingInfo(2, 20, 50),
            new MappingInfo(3, 20, 100));

    @Test
    void percentageOfMaxMarks() {
        assertThat(AttainmentCalculator.percentage(15.0, 20)).isEqualTo(75.0);
        assertThat(AttainmentCalculator.percentage(null, 20)).isNull();
    }

    @Test
    void outcomeAttainmentIsWeightedAverageOfMappedAssessments() {
        // quiz 16/20 = 80%, midterm 30/50 = 60%, final 45/100 = 45%
        Map<Long, Double> marks = Map.of(1L, 16.0, 2L, 30.0, 3L, 45.0);

        Map<Long, Double> result = AttainmentCalculator.studentOutcomeAttainment(marks, assessments, mappings, List.of(10L, 20L, 30L));

        // LO10 = (100·80 + 50·60) / 150 = 73.33
        assertThat(result.get(10L)).isEqualTo(73.33);
        // LO20 = (50·60 + 100·45) / 150 = 50.0
        assertThat(result.get(20L)).isEqualTo(50.0);
        // LO30 has no mapped assessments
        assertThat(result).containsKey(30L);
        assertThat(result.get(30L)).isNull();
    }

    @Test
    void ungradedAssessmentsAreIgnoredAndNothingGradedGivesNull() {
        Map<Long, Double> onlyQuiz = Map.of(1L, 10.0); // 50%
        Map<Long, Double> result = AttainmentCalculator.studentOutcomeAttainment(onlyQuiz, assessments, mappings, List.of(10L, 20L));
        assertThat(result.get(10L)).isEqualTo(50.0);
        assertThat(result.get(20L)).isNull();

        Map<Long, Double> none = AttainmentCalculator.studentOutcomeAttainment(Map.of(), assessments, mappings, List.of(10L));
        assertThat(none.get(10L)).isNull();
    }

    @Test
    void weightedCourseScoreUsesWeightage() {
        Map<Long, Double> marks = Map.of(1L, 16.0, 2L, 30.0, 3L, 45.0);
        // (10·80 + 30·60 + 60·45) / 100 = 53.0
        assertThat(AttainmentCalculator.weightedCourseScore(marks, assessments.values())).isEqualTo(53.0);
        // only quiz + midterm graded: (10·80 + 30·60) / 40 = 65.0
        assertThat(AttainmentCalculator.weightedCourseScore(Map.of(1L, 16.0, 2L, 30.0), assessments.values())).isEqualTo(65.0);
        assertThat(AttainmentCalculator.weightedCourseScore(Map.of(), assessments.values())).isNull();
    }

    @Test
    void classOutcomeCountsStudentsAtOrAboveThreshold() {
        ClassOutcomeStats stats = AttainmentCalculator.classOutcome(Arrays.asList(60.0, 59.99, 80.0, null, 40.0), 60);
        assertThat(stats.assessed()).isEqualTo(4);
        assertThat(stats.attained()).isEqualTo(2);          // 60.0 counts, 59.99 does not
        assertThat(stats.attainmentPercent()).isEqualTo(50.0);
        assertThat(stats.averageScore()).isEqualTo(60.0);   // (60 + 59.99 + 80 + 40) / 4 = 59.9975 → 60.0
    }

    @Test
    void classOutcomeWithNobodyAssessed() {
        ClassOutcomeStats stats = AttainmentCalculator.classOutcome(Arrays.asList(null, null), 60);
        assertThat(stats.assessed()).isZero();
        assertThat(stats.attainmentPercent()).isNull();
    }

    @Test
    void levelsFollowCutoffs() {
        assertThat(AttainmentCalculator.level(70.0, 70, 60, 50)).isEqualTo(3);
        assertThat(AttainmentCalculator.level(69.99, 70, 60, 50)).isEqualTo(2);
        assertThat(AttainmentCalculator.level(50.0, 70, 60, 50)).isEqualTo(1);
        assertThat(AttainmentCalculator.level(49.0, 70, 60, 50)).isZero();
        assertThat(AttainmentCalculator.level(null, 70, 60, 50)).isZero();
    }

    @Test
    void statusBands() {
        assertThat(AttainmentCalculator.status(65.0, 60)).isEqualTo(OutcomeStatus.ATTAINED);
        assertThat(AttainmentCalculator.status(64.99, 60)).isEqualTo(OutcomeStatus.BORDERLINE);
        assertThat(AttainmentCalculator.status(60.0, 60)).isEqualTo(OutcomeStatus.BORDERLINE);
        assertThat(AttainmentCalculator.status(40.0, 60)).isEqualTo(OutcomeStatus.NEEDS_WORK);  // gap exactly 20
        assertThat(AttainmentCalculator.status(39.99, 60)).isEqualTo(OutcomeStatus.CRITICAL);
        assertThat(AttainmentCalculator.status(null, 60)).isEqualTo(OutcomeStatus.NOT_ASSESSED);
    }

    @Test
    void atRiskRules() {
        assertThat(AttainmentCalculator.atRisk(55.0, 60, 0)).isTrue();
        assertThat(AttainmentCalculator.atRisk(75.0, 60, 2)).isTrue();
        assertThat(AttainmentCalculator.atRisk(75.0, 60, 1)).isFalse();
        assertThat(AttainmentCalculator.atRisk(null, 60, 0)).isFalse();
    }

    @Test
    void meanIgnoresNulls() {
        assertThat(AttainmentCalculator.mean(Arrays.asList(50.0, null, 70.0))).isEqualTo(60.0);
        assertThat(AttainmentCalculator.mean(Arrays.asList(null, null))).isNull();
    }
}
