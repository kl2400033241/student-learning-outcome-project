package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.attainment.AssessmentScoreDto;
import com.fsad.outcometrack.dto.attainment.CourseAttainmentResponse;
import com.fsad.outcometrack.dto.attainment.OutcomeAttainmentDto;
import com.fsad.outcometrack.dto.attainment.StudentOutcomeDto;
import com.fsad.outcometrack.dto.attainment.StudentProgressResponse;
import com.fsad.outcometrack.dto.attainment.WeakAreaDto;
import com.fsad.outcometrack.security.UserPrincipal;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** CSV exports built from the same numbers the dashboards show. */
@Service
public class ReportService {

    private final AttainmentService attainmentService;

    public ReportService(AttainmentService attainmentService) {
        this.attainmentService = attainmentService;
    }

    public record CsvFile(String filename, String content) {
    }

    public CsvFile outcomeReport(Long courseId, UserPrincipal user) {
        CourseAttainmentResponse c = attainmentService.courseAttainment(courseId, user);
        StringBuilder sb = new StringBuilder();
        line(sb, "Course", c.courseCode() + " - " + c.courseTitle());
        line(sb, "Attainment threshold (%)", num(c.attainmentThreshold().doubleValue()));
        line(sb, "Target (% of students)", num(c.targetAttainment().doubleValue()));
        line(sb, "Enrolled students", String.valueOf(c.enrolledStudents()));
        line(sb, "Overall attainment (%)", num(c.overallAttainmentPercent()));
        line(sb, "Outcomes met", c.outcomesMet() + " / " + c.outcomesTotal());
        line(sb, "At-risk students", String.valueOf(c.atRiskStudents()));
        sb.append('\n');
        line(sb, "Outcome", "Title", "Bloom level", "Mapped assessments", "Students assessed", "Students attained",
                "Class attainment (%)", "Average score (%)", "Level (0-3)", "Met");
        for (OutcomeAttainmentDto o : c.outcomes()) {
            line(sb, o.code(), o.title(), o.bloomLevel().name(), String.valueOf(o.mappedAssessments()),
                    String.valueOf(o.assessedStudents()), String.valueOf(o.attainedStudents()),
                    num(o.classAttainmentPercent()), num(o.averageScore()), String.valueOf(o.level()), o.met() ? "Yes" : "No");
        }
        return new CsvFile(c.courseCode() + "-outcome-report.csv", sb.toString());
    }

    public CsvFile studentReport(Long courseId, Long studentId, UserPrincipal user) {
        StudentProgressResponse p = attainmentService.studentProgress(courseId, studentId, user);
        StringBuilder sb = new StringBuilder();
        line(sb, "Student", p.studentName());
        line(sb, "Course", p.courseCode() + " - " + p.courseTitle());
        line(sb, "Overall outcome attainment (%)", num(p.overallAttainment()));
        line(sb, "Weighted course score (%)", num(p.weightedScore()));
        line(sb, "Assessments graded", p.gradedAssessments() + " / " + p.totalAssessments());
        line(sb, "Outcomes attained", p.outcomesAttained() + " / " + p.outcomesTotal());
        line(sb, "At risk", p.atRisk() ? "Yes" : "No");
        sb.append('\n');
        line(sb, "Outcome", "Title", "Attainment (%)", "Class average (%)", "Status");
        for (StudentOutcomeDto o : p.outcomes()) {
            line(sb, o.code(), o.title(), num(o.attainment()), num(o.classAverage()), o.status().name());
        }
        sb.append('\n');
        line(sb, "Assessment", "Type", "Date", "Marks", "Max marks", "Score (%)", "Class average (%)", "Outcomes");
        for (AssessmentScoreDto a : p.assessments()) {
            line(sb, a.title(), a.type().name(), a.conductedOn() == null ? "" : a.conductedOn().toString(),
                    a.marksObtained() == null ? "" : a.marksObtained().stripTrailingZeros().toPlainString(),
                    a.maxMarks().stripTrailingZeros().toPlainString(), num(a.percentage()), num(a.classAverage()),
                    String.join(" ", a.outcomeCodes()));
        }
        if (!p.weakAreas().isEmpty()) {
            sb.append('\n');
            line(sb, "Weak outcome", "Attainment (%)", "Gap", "Severity", "Recommendations");
            for (WeakAreaDto w : p.weakAreas()) {
                line(sb, w.outcomeCode(), num(w.attainment()), num(w.gap()), w.severity().name(),
                        String.join(" | ", w.recommendations()));
            }
        }
        String safeName = p.studentName().replaceAll("[^A-Za-z0-9]+", "-");
        return new CsvFile(p.courseCode() + "-" + safeName + "-progress.csv", sb.toString());
    }

    private static void line(StringBuilder sb, String... cells) {
        sb.append(Stream.of(cells).map(ReportService::escape).collect(Collectors.joining(","))).append('\n');
    }

    static String escape(String value) {
        if (value == null) {
            return "";
        }
        String v = value;
        // Neutralise spreadsheet formula injection
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0 && !isNumber(v)) {
            v = "'" + v;
        }
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    private static boolean isNumber(String v) {
        try {
            Double.parseDouble(v);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String num(Double value) {
        return value == null ? "" : String.format(Locale.ROOT, "%.2f", value);
    }
}
