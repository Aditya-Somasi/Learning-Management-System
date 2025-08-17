package com.zebra.lms.lms_backend.controller;

import com.zebra.lms.lms_backend.dto.CourseAccessRequestDto;
import com.zebra.lms.lms_backend.dto.CourseAccessResponseDto;
import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.CourseAccessService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    // USER → Request access
    @PostMapping("/request")
    public ResponseEntity<CourseAccessResponseDto> requestAccess(@RequestBody CourseAccessRequestDto request) {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CourseAccess saved = courseAccessService.requestAccess(user, course);
        return ResponseEntity.ok(toDto(saved));
    }

    // ADMIN → Approve
    @PutMapping("/{accessId}/approve")
    public ResponseEntity<CourseAccessResponseDto> approve(@PathVariable Long accessId) {
        CourseAccess updated = courseAccessService.approveAccess(accessId);
        return ResponseEntity.ok(toDto(updated));
    }

    // ADMIN → Reject
    @PutMapping("/{accessId}/reject")
    public ResponseEntity<CourseAccessResponseDto> reject(@PathVariable Long accessId) {
        CourseAccess updated = courseAccessService.rejectAccess(accessId);
        return ResponseEntity.ok(toDto(updated));
    }

    // ADMIN → Revoke
    @PutMapping("/{accessId}/revoke")
    public ResponseEntity<CourseAccessResponseDto> revoke(@PathVariable Long accessId) {
        CourseAccess updated = courseAccessService.revokeAccess(accessId);
        return ResponseEntity.ok(toDto(updated));
    }

    // ADMIN → View all requests
    @GetMapping
    public ResponseEntity<List<CourseAccessResponseDto>> getAllRequests() {
        List<CourseAccessResponseDto> requests = courseAccessService.getAccessByCourse(null).stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(requests);
    }

    // Helper method to map entity → DTO
    private CourseAccessResponseDto toDto(CourseAccess access) {
        return new CourseAccessResponseDto(
                access.getId(),
                access.getCourse().getId(),
                access.getUser().getId(),
                access.getStatus().name()
        );
    }
}
