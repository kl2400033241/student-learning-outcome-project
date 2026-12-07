package com.fsad.outcometrack.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

/** Links an assessment to a learning outcome with a weight: how much of the assessment measures that outcome. */
@Entity
@Table(name = "assessment_outcomes",
        uniqueConstraints = @UniqueConstraint(name = "uk_assessment_outcome", columnNames = {"assessment_id", "outcome_id"}))
public class AssessmentOutcome extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "outcome_id", nullable = false)
    private LearningOutcome learningOutcome;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weight;

    public AssessmentOutcome() {}

    public AssessmentOutcome(Assessment assessment, LearningOutcome learningOutcome, BigDecimal weight) {
        this.assessment = assessment;
        this.learningOutcome = learningOutcome;
        this.weight = weight;
    }

    public Assessment getAssessment() { return assessment; }
    public void setAssessment(Assessment assessment) { this.assessment = assessment; }
    public LearningOutcome getLearningOutcome() { return learningOutcome; }
    public void setLearningOutcome(LearningOutcome learningOutcome) { this.learningOutcome = learningOutcome; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
}
