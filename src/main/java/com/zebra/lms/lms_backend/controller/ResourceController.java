package com.zebra.lms.lms_backend.controller;

import com.zebra.lms.lms_backend.dto.ResourceRequestDto;
import com.zebra.lms.lms_backend.dto.ResourceResponseDto;
import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.Resource;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.entity.Video;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.exception.UnauthorizedException;
import com.zebra.lms.lms_backend.repository.CourseAccessRepository;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.ResourceService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.zebra.lms.lms_backend.exception.BadRequestException;

@RestController
@RequestMapping("/api/v1/courses/{courseId}/resources")
public class ResourceController {

    private final ResourceService resourceService;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseAccessRepository courseAccessRepository;

    public ResourceController(ResourceService resourceService,
            CourseRepository courseRepository,
            UserRepository userRepository,
            CourseAccessRepository courseAccessRepository) {
        this.resourceService = resourceService;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.courseAccessRepository = courseAccessRepository;
    }

    // USER → Get resources (only if approved)
    @GetMapping
    public ResponseEntity<List<ResourceResponseDto>> getResources(@PathVariable Long courseId,
            Authentication auth) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean hasAccess = courseAccessRepository.existsByUserAndCourseAndStatus(
                user, course, CourseAccess.AccessStatus.APPROVED);

        if (!hasAccess) {
            throw new UnauthorizedException("You do not have access to this course");
        }

        List<ResourceResponseDto> resources = resourceService.getResourcesByCourse(course)
                .stream()
                .map(r -> new ResourceResponseDto(
                        r.getId(),
                        r.getResourceUrl(),
                        r.getType().name(),
                        r.getCourse().getId(),
                        r.getVideo() != null ? r.getVideo().getId() : null))
                .toList();

        return ResponseEntity.ok(resources);
    }

    // ADMIN → Add resource
    @PostMapping
    public ResponseEntity<ResourceResponseDto> addResource(@PathVariable Long courseId,
            @RequestBody ResourceRequestDto request) {
        if (request.getType() == null || request.getResourceUrl() == null) {
            throw new BadRequestException("Resource type and URL are required");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Video video = null;
        if (request.getVideoId() != null) {
            video = new Video();
            video.setId(request.getVideoId()); // reference only
        }

        Resource resource = Resource.builder()
                .resourceUrl(request.getResourceUrl())
                .type(Resource.ResourceType.valueOf(request.getType()))
                .build();

        Resource saved = resourceService.addResource(resource, course, video);

        return ResponseEntity.ok(new ResourceResponseDto(
                saved.getId(),
                saved.getResourceUrl(),
                saved.getType().name(),
                saved.getCourse().getId(),
                saved.getVideo() != null ? saved.getVideo().getId() : null));
    }

    // ADMIN → Delete resource

    @DeleteMapping("/{resourceId}")
    public ResponseEntity<String> deleteResource(@PathVariable Long courseId,
            @PathVariable Long resourceId) {
        resourceService.getResourceById(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        resourceService.deleteResource(resourceId);
        return ResponseEntity.ok("Resource deleted successfully");
    }

}
