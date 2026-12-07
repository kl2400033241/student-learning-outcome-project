package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.common.PageResponse;
import com.fsad.outcometrack.dto.user.UserCreateRequest;
import com.fsad.outcometrack.dto.user.UserResponse;
import com.fsad.outcometrack.dto.user.UserUpdateRequest;
import com.fsad.outcometrack.entity.User;
import com.fsad.outcometrack.entity.enums.Role;
import com.fsad.outcometrack.exception.BadRequestException;
import com.fsad.outcometrack.exception.DuplicateResourceException;
import com.fsad.outcometrack.exception.ResourceNotFoundException;
import com.fsad.outcometrack.mapper.DtoMapper;
import com.fsad.outcometrack.repository.CourseRepository;
import com.fsad.outcometrack.repository.EnrollmentRepository;
import com.fsad.outcometrack.repository.ScoreRepository;
import com.fsad.outcometrack.repository.UserRepository;
import com.fsad.outcometrack.security.UserPrincipal;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ScoreRepository scoreRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, CourseRepository courseRepository,
                       EnrollmentRepository enrollmentRepository, ScoreRepository scoreRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.scoreRepository = scoreRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> search(Role role, String q, int page, int size) {
        List<Role> roles = role == null ? Arrays.asList(Role.values()) : List.of(role);
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by("fullName"));
        return PageResponse.of(userRepository.search(roles, likePattern(q), pageable), DtoMapper::toUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> searchStudents(String q) {
        return userRepository.searchActiveStudents(likePattern(q), PageRequest.of(0, 50)).stream()
                .map(DtoMapper::toUser).toList();
    }

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        User user = new User(request.fullName().trim(), email, passwordEncoder.encode(request.password()), request.role());
        return DtoMapper.toUser(userRepository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request, UserPrincipal actor) {
        User user = find(id);
        String email = request.email().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        if (user.getId().equals(actor.getId()) && request.role() != user.getRole()) {
            throw new BadRequestException("You cannot change your own role");
        }
        if (user.getRole() == Role.TEACHER && request.role() != Role.TEACHER && courseRepository.existsByTeacherId(id)) {
            throw new BadRequestException("Reassign this teacher's courses before changing their role");
        }
        if (user.getRole() == Role.STUDENT && request.role() != Role.STUDENT) {
            enrollmentRepository.deleteByStudentId(id);
            scoreRepository.deleteByStudentId(id);
        }
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setRole(request.role());
        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().length() < 8) {
                throw new BadRequestException("Password must be at least 8 characters");
            }
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return DtoMapper.toUser(user);
    }

    @Transactional
    public UserResponse setActive(Long id, boolean active, UserPrincipal actor) {
        if (id.equals(actor.getId()) && !active) {
            throw new BadRequestException("You cannot deactivate your own account");
        }
        User user = find(id);
        user.setActive(active);
        return DtoMapper.toUser(user);
    }

    @Transactional
    public void delete(Long id, UserPrincipal actor) {
        if (id.equals(actor.getId())) {
            throw new BadRequestException("You cannot delete your own account");
        }
        User user = find(id);
        if (courseRepository.existsByTeacherId(id)) {
            throw new BadRequestException("This teacher still owns courses; reassign or delete them first");
        }
        scoreRepository.deleteByStudentId(id);
        scoreRepository.clearGrader(id);
        enrollmentRepository.deleteByStudentId(id);
        userRepository.delete(user);
    }

    private User find(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private static String likePattern(String q) {
        return q == null || q.isBlank() ? "%" : "%" + q.trim().toLowerCase() + "%";
    }
}
