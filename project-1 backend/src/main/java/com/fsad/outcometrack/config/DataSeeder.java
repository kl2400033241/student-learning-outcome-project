package com.fsad.outcometrack.config;

import com.fsad.outcometrack.entity.Assessment;
import com.fsad.outcometrack.entity.AssessmentOutcome;
import com.fsad.outcometrack.entity.Course;
import com.fsad.outcometrack.entity.Enrollment;
import com.fsad.outcometrack.entity.LearningOutcome;
import com.fsad.outcometrack.entity.Score;
import com.fsad.outcometrack.entity.User;
import com.fsad.outcometrack.entity.enums.AssessmentType;
import com.fsad.outcometrack.entity.enums.BloomLevel;
import com.fsad.outcometrack.entity.enums.Role;
import com.fsad.outcometrack.repository.CourseRepository;
import com.fsad.outcometrack.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Always makes sure the admin account exists. When {@code app.seed.enabled=true} and the database has no courses,
 * also loads a demo teacher, six students and two fully graded courses so the dashboards have data on first run.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedEnabled;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(UserRepository userRepository, CourseRepository courseRepository, PasswordEncoder passwordEncoder,
                      @Value("${app.seed.enabled}") boolean seedEnabled,
                      @Value("${app.seed.admin-email}") String adminEmail,
                      @Value("${app.seed.admin-password}") String adminPassword) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedEnabled = seedEnabled;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!userRepository.existsByEmailIgnoreCase(adminEmail)) {
            userRepository.save(new User("System Administrator", adminEmail.toLowerCase(),
                    passwordEncoder.encode(adminPassword), Role.ADMIN));
            log.info("Created admin account {}", adminEmail);
        }
        if (seedEnabled && courseRepository.count() == 0) {
            seedDemoData();
        }
    }

    private void seedDemoData() {
        User teacher = user("Dr. Priya Sharma", "teacher@outcometrack.dev", "Teacher@123", Role.TEACHER);
        String[] names = {"Aarav Patel", "Diya Reddy", "Rohan Mehta", "Sneha Iyer", "Kabir Singh", "Ananya Rao"};
        double[] ability = {0.90, 0.80, 0.71, 0.63, 0.54, 0.44};
        List<User> students = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            students.add(user(names[i], "student" + (i + 1) + "@outcometrack.dev", "Student@123", Role.STUDENT));
        }

        Random random = new Random(42);

        Course dsa = course("CS301", "Data Structures & Algorithms",
                "Design, analyse and implement fundamental data structures and algorithms.", "Fall 2026", 4, teacher);
        LearningOutcome[] dsaLos = {
                outcome(dsa, "CLO1", "Explain time and space complexity using asymptotic notation", BloomLevel.UNDERSTAND),
                outcome(dsa, "CLO2", "Implement linear and hierarchical data structures", BloomLevel.APPLY),
                outcome(dsa, "CLO3", "Apply graph algorithms to solve routing problems", BloomLevel.APPLY),
                outcome(dsa, "CLO4", "Analyse trade-offs between algorithm design paradigms", BloomLevel.ANALYZE)};
        Assessment[] dsaAs = {
                assessment(dsa, "Quiz 1: Complexity", AssessmentType.QUIZ, 20, 10, LocalDate.of(2026, 9, 10)),
                assessment(dsa, "Assignment 1: Linked Lists & Trees", AssessmentType.ASSIGNMENT, 50, 15, LocalDate.of(2026, 9, 24)),
                assessment(dsa, "Midterm Exam", AssessmentType.MIDTERM, 100, 25, LocalDate.of(2026, 10, 15)),
                assessment(dsa, "Lab: Shortest Paths", AssessmentType.LAB, 30, 15, LocalDate.of(2026, 11, 5)),
                assessment(dsa, "Final Exam", AssessmentType.FINAL, 100, 35, LocalDate.of(2026, 11, 28))};
        map(dsaAs[0], dsaLos[0], 100);
        map(dsaAs[1], dsaLos[1], 100);
        map(dsaAs[2], dsaLos[0], 30);
        map(dsaAs[2], dsaLos[1], 40);
        map(dsaAs[2], dsaLos[3], 30);
        map(dsaAs[3], dsaLos[2], 100);
        map(dsaAs[4], dsaLos[2], 40);
        map(dsaAs[4], dsaLos[3], 60);
        // Per-outcome difficulty: CLO1 easy (met by most), CLO3 hard (class falls short of target).
        enrollAndGrade(dsa, students, ability, new double[]{0.09, 0.04, -0.11, -0.02}, dsaAs, dsaAs.length, teacher, random);

        Course dbms = course("CS305", "Database Management Systems",
                "Relational modelling, SQL, normalisation and transaction processing.", "Fall 2026", 3, teacher);
        LearningOutcome[] dbLos = {
                outcome(dbms, "CLO1", "Model data using ER diagrams and the relational model", BloomLevel.APPLY),
                outcome(dbms, "CLO2", "Write SQL queries involving joins, aggregation and subqueries", BloomLevel.APPLY),
                outcome(dbms, "CLO3", "Normalise schemas and justify design decisions", BloomLevel.EVALUATE),
                outcome(dbms, "CLO4", "Describe transactions, concurrency control and recovery", BloomLevel.UNDERSTAND)};
        Assessment[] dbAs = {
                assessment(dbms, "Quiz 1: ER Modelling", AssessmentType.QUIZ, 10, 10, LocalDate.of(2026, 9, 12)),
                assessment(dbms, "SQL Lab Assignment", AssessmentType.LAB, 40, 20, LocalDate.of(2026, 10, 1)),
                assessment(dbms, "Midterm Exam", AssessmentType.MIDTERM, 60, 25, LocalDate.of(2026, 10, 20)),
                assessment(dbms, "Schema Design Project", AssessmentType.PROJECT, 50, 20, LocalDate.of(2026, 11, 18)),
                assessment(dbms, "Final Exam", AssessmentType.FINAL, 100, 25, LocalDate.of(2026, 12, 15))};
        map(dbAs[0], dbLos[0], 100);
        map(dbAs[1], dbLos[1], 100);
        map(dbAs[2], dbLos[0], 30);
        map(dbAs[2], dbLos[1], 30);
        map(dbAs[2], dbLos[2], 40);
        map(dbAs[3], dbLos[0], 40);
        map(dbAs[3], dbLos[2], 60);
        map(dbAs[4], dbLos[2], 30);
        map(dbAs[4], dbLos[3], 70);
        // The final exam has not happened yet: only the first four assessments are graded.
        // CLO4 is only measured by the final, so it stays "not assessed".
        enrollAndGrade(dbms, students, ability, new double[]{0.07, -0.12, 0.0, 0.0}, dbAs, 4, teacher, random);

        courseRepository.save(dsa);
        courseRepository.save(dbms);
        log.info("Seeded demo data: teacher@outcometrack.dev / Teacher@123, student1..6@outcometrack.dev / Student@123");
    }

    private void enrollAndGrade(Course course, List<User> students, double[] ability, double[] outcomeDifficulty,
                                Assessment[] assessments, int gradedCount, User grader, Random random) {
        for (int i = 0; i < students.size(); i++) {
            User student = students.get(i);
            course.getEnrollments().add(new Enrollment(course, student));
            // Outcome difficulty for the whole class, plus a little individual strength/weakness per outcome.
            double[] affinity = new double[course.getOutcomes().size()];
            for (int k = 0; k < affinity.length; k++) {
                affinity[k] = outcomeDifficulty[k] + (random.nextDouble() - 0.5) * 0.12;
            }
            for (int j = 0; j < gradedCount; j++) {
                Assessment a = assessments[j];
                double bias = a.getOutcomeMappings().stream()
                        .mapToDouble(m -> affinity[course.getOutcomes().indexOf(m.getLearningOutcome())])
                        .average().orElse(0);
                double ratio = Math.max(0.08, Math.min(1.0, ability[i] + bias + (random.nextDouble() - 0.5) * 0.12));
                BigDecimal marks = BigDecimal.valueOf(Math.round(ratio * a.getMaxMarks().doubleValue() * 2) / 2.0)
                        .setScale(2, RoundingMode.HALF_UP);
                Score score = new Score();
                score.setAssessment(a);
                score.setStudent(student);
                score.setMarksObtained(marks);
                score.setGradedAt(Instant.now());
                score.setGradedBy(grader);
                a.getScores().add(score);
            }
        }
    }

    private User user(String name, String email, String password, Role role) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> userRepository.save(new User(name, email, passwordEncoder.encode(password), role)));
    }

    private static Course course(String code, String title, String description, String semester, int credits, User teacher) {
        Course c = new Course();
        c.setCode(code);
        c.setTitle(title);
        c.setDescription(description);
        c.setSemester(semester);
        c.setCredits(credits);
        c.setTeacher(teacher);
        return c;
    }

    private static LearningOutcome outcome(Course course, String code, String title, BloomLevel level) {
        LearningOutcome o = new LearningOutcome();
        o.setCourse(course);
        o.setCode(code);
        o.setTitle(title);
        o.setBloomLevel(level);
        course.getOutcomes().add(o);
        return o;
    }

    private static Assessment assessment(Course course, String title, AssessmentType type, int maxMarks, int weightage,
                                         LocalDate date) {
        Assessment a = new Assessment();
        a.setCourse(course);
        a.setTitle(title);
        a.setType(type);
        a.setMaxMarks(BigDecimal.valueOf(maxMarks));
        a.setWeightage(BigDecimal.valueOf(weightage));
        a.setConductedOn(date);
        course.getAssessments().add(a);
        return a;
    }

    private static void map(Assessment a, LearningOutcome o, int weight) {
        a.getOutcomeMappings().add(new AssessmentOutcome(a, o, BigDecimal.valueOf(weight)));
    }
}
