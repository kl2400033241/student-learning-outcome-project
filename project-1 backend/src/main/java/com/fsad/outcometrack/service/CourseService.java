package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.course.CourseRequest;
import com.fsad.outcometrack.dto.course.CourseResponse;
import com.fsad.outcometrack.entity.Course;
import com.fsad.outcometrack.entity.User;
import com.fsad.outcometrack.entity.enums.Role;
import com.fsad.outcometrack.exception.BadRequestException;
import com.fsad.outcometrack.exception.DuplicateResourceException;
import com.fsad.outcometrack.exception.ResourceNotFoundException;
import com.fsad.outcometrack.mapper.DtoMapper;
import com.fsad.outcometrack.repository.CourseRepository;
import com.fsad.outcometrack.repository.UserRepository;
import com.fsad.outcometrack.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseAccessGuard guard;

    public CourseService(CourseRepository courseRepository, UserRepository userRepository, CourseAccessGuard guard) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.guard = guard;
    }

    /** Admin: all courses; teacher: own courses; student: enrolled courses. */
    @Transactional(readOnly = true)
    public List<CourseResponse> listFor(UserPrincipal user) {
        List<Course> courses = switch (user.getRole()) {
            case ADMIN -> courseRepository.findAllWithTeacher();
            case TEACHER -> courseRepository.findByTeacherId(user.getId());
            case STUDENT -> courseRepository.findByStudentId(user.getId());
        };
        return courses.stream().map(DtoMapper::toCourse).toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse get(Long id, UserPrincipal user) {
        return DtoMapper.toCourse(guard.requireViewable(id, user));
    }

    @Transactional
    public CourseResponse create(CourseRequest request, UserPrincipal user) {
        String code = request.code().trim().toUpperCase();
        if (courseRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Course code " + code + " already exists");
        }
        Course course = new Course();
        course.setCode(code);
        apply(course, request);
        course.setTeacher(resolveTeacher(request.teacherId(), user));
        return DtoMapper.toCourse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request, UserPrincipal user) {
        Course course = guard.requireManageable(id, user);
        String code = request.code().trim().toUpperCase();
        if (!course.getCode().equalsIgnoreCase(code) && courseRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Course code " + code + " already exists");
        }
        course.setCode(code);
        apply(course, request);
        if (user.isAdmin() && request.teacherId() != null) {
            course.setTeacher(resolveTeacher(request.teacherId(), user));
        }
        return DtoMapper.toCourse(course);
    }

    @Transactional
    public void delete(Long id, UserPrincipal user) {
        courseRepository.delete(guard.requireManageable(id, user));
    }

    private void apply(Course course, CourseRequest r) {
        course.setTitle(r.title().trim());
        course.setDescription(r.description());
        course.setSemester(r.semester());
        course.setCredits(r.credits());
        course.setAttainmentThreshold(r.attainmentThreshold() != null ? r.attainmentThreshold() : BigDecimal.valueOf(60));
        course.setTargetAttainment(r.targetAttainment() != null ? r.targetAttainment() : BigDecimal.valueOf(70));
    }

    /** Teachers own what they create; admins may assign any teacher (or themselves when none is given). */
    private User resolveTeacher(Long teacherId, UserPrincipal user) {
        Long ownerId = user.isAdmin() && teacherId != null ? teacherId : user.getId();
        User owner = userRepository.findById(ownerId).orElseThrow(() -> new ResourceNotFoundException("User", ownerId));
        if (owner.getRole() == Role.STUDENT) {
            throw new BadRequestException("A course must be owned by a teacher or admin");
        }
        return owner;
    }
}
