package com.fsad.outcometrack.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
public class Course extends BaseEntity {

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 40)
    private String semester;

    private Integer credits;

    /** Minimum % a student needs on an outcome for it to count as attained. */
    @Column(name = "attainment_threshold", nullable = false, precision = 5, scale = 2)
    private BigDecimal attainmentThreshold = BigDecimal.valueOf(60);

    /** % of students that must attain an outcome for the class to meet it (level 3). */
    @Column(name = "target_attainment", nullable = false, precision = 5, scale = 2)
    private BigDecimal targetAttainment = BigDecimal.valueOf(70);

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LearningOutcome> outcomes = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Assessment> assessments = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Enrollment> enrollments = new ArrayList<>();

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public Integer getCredits() { return credits; }
    public void setCredits(Integer credits) { this.credits = credits; }
    public BigDecimal getAttainmentThreshold() { return attainmentThreshold; }
    public void setAttainmentThreshold(BigDecimal attainmentThreshold) { this.attainmentThreshold = attainmentThreshold; }
    public BigDecimal getTargetAttainment() { return targetAttainment; }
    public void setTargetAttainment(BigDecimal targetAttainment) { this.targetAttainment = targetAttainment; }
    public User getTeacher() { return teacher; }
    public void setTeacher(User teacher) { this.teacher = teacher; }
    public List<LearningOutcome> getOutcomes() { return outcomes; }
    public List<Assessment> getAssessments() { return assessments; }
    public List<Enrollment> getEnrollments() { return enrollments; }
}
