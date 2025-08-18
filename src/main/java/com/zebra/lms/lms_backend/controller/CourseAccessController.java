package com.zebra.lms.lms_backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zebra.lms.lms_backend.dto.CourseAccessRequestDto;
import com.zebra.lms.lms_backend.dto.CourseAccessResponseDto;
import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.CourseAccessService;

@RestController
@RequestMapping("/api/v1/course-access")
public class CourseAccessController {

    private final CourseAccessService courseAccessService;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseAccessController(CourseAccessService courseAccessService,
            CourseRepository courseRepository,
            UserRepository userRepository) {
        this.courseAccessService = courseAccessService;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/request")
    public ResponseEntity<CourseAccessResponseDto> requestAccess(
            @RequestBody CourseAccessRequestDto request,
            Authentication authentication) {

        // Get the logged-in username
        String username = authentication.getName();

        // Fetch the user entity
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Fetch the course
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        // Request access
        CourseAccess saved = courseAccessService.requestAccess(user, course);

        return ResponseEntity.ok(toDto(saved));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{accessId}/approve")
    public ResponseEntity<CourseAccessResponseDto> approve(@PathVariable Long accessId) {
        CourseAccess updated = courseAccessService.approveAccess(accessId);
        return ResponseEntity.ok(toDto(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{accessId}/reject")
    public ResponseEntity<CourseAccessResponseDto> reject(@PathVariable Long accessId) {
        CourseAccess updated = courseAccessService.rejectAccess(accessId);
        return ResponseEntity.ok(toDto(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{accessId}/revoke")
    public ResponseEntity<CourseAccessResponseDto> revoke(@PathVariable Long accessId) {
        CourseAccess updated = courseAccessService.revokeAccess(accessId);
        return ResponseEntity.ok(toDto(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<CourseAccessResponseDto>> getAllRequests() {
        List<CourseAccessResponseDto> requests = courseAccessService.getAccessByCourse(null).stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(requests);
    }

    // List by course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<CourseAccessResponseDto>> getByCourse(@PathVariable Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        List<CourseAccessResponseDto> out = courseAccessService.getAccessByCourse(course)
                .stream().map(this::toDto).toList();
        return ResponseEntity.ok(out);
    }

    // List by user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CourseAccessResponseDto>> getByUser(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<CourseAccessResponseDto> out = courseAccessService.getAccessByUser(user)
                .stream().map(this::toDto).toList();
        return ResponseEntity.ok(out);
    }

    private CourseAccessResponseDto toDto(CourseAccess access) {
        return new CourseAccessResponseDto(
                access.getId(),
                access.getCourse().getId(),
                access.getUser().getId(),
                access.getCourse().getTitle(),
                access.getCourse().getDescription(),
                access.getCourse().getCategory(),
                access.getCourse().getLevel(),
                access.getCourse().getLanguage(),
                access.getCourse().getThumbnailUrl(),
                access.getCourse().getEstimatedDuration(),
                access.getStatus().name(),
                access.getRequestedAt(),
                access.getApprovedAt());
    }

}
