package com.zebra.lms.lms_backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zebra.lms.lms_backend.dto.CourseRequestDto;
import com.zebra.lms.lms_backend.dto.CourseResponseDto;
import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.exception.BadRequestException;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.CourseService;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    private final CourseService courseService;
    private final UserRepository userRepository;

    public CourseController(CourseService courseService, UserRepository userRepository) {
        this.courseService = courseService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<CourseResponseDto>> getPublishedCourses() {
        List<CourseResponseDto> courses = courseService.getPublishedCourses()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(courses);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CourseResponseDto> createCourse(@RequestBody CourseRequestDto request, Authentication auth) {
        User admin = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        Course course = toEntity(request);
        Course saved = courseService.createCourse(course, admin);
        return ResponseEntity.ok(toDto(saved));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CourseResponseDto> updateCourse(@PathVariable Long id,
            @RequestBody CourseRequestDto request) {
        Course courseDetails = toEntity(request);
        Course updated = courseService.updateCourse(id, courseDetails);
        return ResponseEntity.ok(toDto(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok("Course deleted successfully");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/publish")
    public ResponseEntity<CourseResponseDto> publishCourse(@PathVariable Long id) {
        Course updated = courseService.updateCourseStatus(id, Course.Status.PUBLISHED);
        return ResponseEntity.ok(toDto(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/archive")
    public ResponseEntity<CourseResponseDto> archiveCourse(@PathVariable Long id) {
        Course updated = courseService.updateCourseStatus(id, Course.Status.ARCHIVED);
        return ResponseEntity.ok(toDto(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<CourseResponseDto>> getAllCourses() {
        List<CourseResponseDto> courses = courseService.getAllCourses()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(courses);
    }

    private CourseResponseDto toDto(Course course) {
        return new CourseResponseDto(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getCategory(),
                course.getLevel(),
                course.getLanguage(),
                course.getThumbnailUrl(),
                course.getEstimatedDuration(),
                course.getStatus().name(),
                course.getCreatedBy() != null ? course.getCreatedBy().getUsername() : null);
    }

    private Course toEntity(CourseRequestDto request) {
        Course.Status status;
        try {
            status = request.getStatus() != null
                    ? Course.Status.valueOf(request.getStatus().toUpperCase())
                    : Course.Status.DRAFT;
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid course status: " + request.getStatus());
        }

        return Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .level(request.getLevel())
                .language(request.getLanguage())
                .thumbnailUrl(request.getThumbnailUrl())
                .estimatedDuration(request.getEstimatedDuration())
                .status(status)
                .build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<CourseResponseDto>> searchCourses(@RequestParam("q") String query) {
        List<CourseResponseDto> results = courseService.searchPublishedCourses(query)
                .stream()
                .map(this::toDto)
                .toList();

        return ResponseEntity.ok(results);
    }

}
