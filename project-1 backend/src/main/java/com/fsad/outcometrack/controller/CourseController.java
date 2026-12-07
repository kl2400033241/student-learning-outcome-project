package com.fsad.outcometrack.controller;

import com.fsad.outcometrack.dto.course.CourseRequest;
import com.fsad.outcometrack.dto.course.CourseResponse;
import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /** Admin: all courses · Teacher: own courses · Student: enrolled courses. */
    @GetMapping
    public List<CourseResponse> list(@AuthenticationPrincipal UserPrincipal user) {
        return courseService.listFor(user);
    }

    @GetMapping("/{id}")
    public CourseResponse get(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        return courseService.get(id, user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public CourseResponse create(@Valid @RequestBody CourseRequest request, @AuthenticationPrincipal UserPrincipal user) {
        return courseService.create(request, user);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request,
                                 @AuthenticationPrincipal UserPrincipal user) {
        return courseService.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        courseService.delete(id, user);
    }
}
