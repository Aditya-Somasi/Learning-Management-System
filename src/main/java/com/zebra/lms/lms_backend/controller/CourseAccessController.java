package com.zebra.lms.lms_backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<CourseAccessResponseDto> requestAccess(@RequestBody CourseAccessRequestDto request) {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CourseAccess saved = courseAccessService.requestAccess(user, course);
        return ResponseEntity.ok(toDto(saved));
    }

    @PutMapping("/{accessId}/approve")
    public ResponseEntity<CourseAccessResponseDto> approve(@PathVariable Long accessId) {
        CourseAccess updated = courseAccessService.approveAccess(accessId);
        return ResponseEntity.ok(toDto(updated));
    }

    @PutMapping("/{accessId}/reject")
    public ResponseEntity<CourseAccessResponseDto> reject(@PathVariable Long accessId) {
        CourseAccess updated = courseAccessService.rejectAccess(accessId);
        return ResponseEntity.ok(toDto(updated));
    }

    @PutMapping("/{accessId}/revoke")
    public ResponseEntity<CourseAccessResponseDto> revoke(@PathVariable Long accessId) {
        CourseAccess updated = courseAccessService.revokeAccess(accessId);
        return ResponseEntity.ok(toDto(updated));
    }

    @GetMapping
    public ResponseEntity<List<CourseAccessResponseDto>> getAllRequests() {
        List<CourseAccessResponseDto> requests = courseAccessService.getAccessByCourse(null).stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(requests);
    }

    private CourseAccessResponseDto toDto(CourseAccess access) {
        return new CourseAccessResponseDto(
                access.getId(),
                access.getCourse().getId(),
                access.getUser().getId(),
                access.getStatus().name());
    }
}
