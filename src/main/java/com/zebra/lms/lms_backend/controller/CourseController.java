package com.zebra.lms.lms_backend.controller;

import com.zebra.lms.lms_backend.dto.CourseRequestDto;
import com.zebra.lms.lms_backend.dto.CourseResponseDto;
import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.CourseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    private final CourseService courseService;
    private final UserRepository userRepository;

    public CourseController(CourseService courseService, UserRepository userRepository) {
        this.courseService = courseService;
        this.userRepository = userRepository;
    }

    // USER → List published courses
    @GetMapping
    public ResponseEntity<List<CourseResponseDto>> getPublishedCourses() {
        List<CourseResponseDto> courses = courseService.getPublishedCourses()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(courses);
    }

    // ADMIN → Create course
    @PostMapping
    public ResponseEntity<CourseResponseDto> createCourse(@RequestBody CourseRequestDto request, Authentication auth) {
        User admin = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        Course course = toEntity(request);
        Course saved = courseService.createCourse(course, admin);

        return ResponseEntity.ok(toDto(saved));
    }

    // ADMIN → Update course
    @PutMapping("/{id}")
    public ResponseEntity<CourseResponseDto> updateCourse(@PathVariable Long id,
            @RequestBody CourseRequestDto request) {
        Course courseDetails = toEntity(request);
        Course updated = courseService.updateCourse(id, courseDetails);
        return ResponseEntity.ok(toDto(updated));
    }

    // ADMIN → Delete course
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok("Course deleted successfully");
    }

    // --- Helper Mappers ---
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
        return Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .level(request.getLevel())
                .language(request.getLanguage())
                .thumbnailUrl(request.getThumbnailUrl())
                .estimatedDuration(request.getEstimatedDuration())
                .status(Course.Status.valueOf(request.getStatus()))
                .build();
    }

    // ADMIN → Publish course
    @PatchMapping("/{id}/publish")
    public ResponseEntity<CourseResponseDto> publishCourse(@PathVariable Long id) {
        Course updated = courseService.updateCourseStatus(id, Course.Status.PUBLISHED);
        return ResponseEntity.ok(toDto(updated));
    }

    // ADMIN → Archive course
    @PatchMapping("/{id}/archive")
    public ResponseEntity<CourseResponseDto> archiveCourse(@PathVariable Long id) {
        Course updated = courseService.updateCourseStatus(id, Course.Status.ARCHIVED);
        return ResponseEntity.ok(toDto(updated));
    }

    // ADMIN → List all courses (any status)
    @GetMapping("/all")
    public ResponseEntity<List<CourseResponseDto>> getAllCourses() {
        List<CourseResponseDto> courses = courseService.getAllCourses()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(courses);
    }

}
