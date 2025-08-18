package com.zebra.lms.lms_backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zebra.lms.lms_backend.dto.ResourceRequestDto;
import com.zebra.lms.lms_backend.dto.ResourceResponseDto;
import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.entity.Resource;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.entity.Video;
import com.zebra.lms.lms_backend.exception.BadRequestException;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.exception.UnauthorizedException;
import com.zebra.lms.lms_backend.repository.CourseAccessRepository;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.ResourceService;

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

        @GetMapping
        public ResponseEntity<List<ResourceResponseDto>> getResources(@PathVariable Long courseId,
                        Authentication auth) {
                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

                User user = userRepository.findByUsername(auth.getName())
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                // Allow ADMINs to bypass access check
                boolean isAdmin = user.getRole().name().equals("ADMIN");
                boolean hasAccess = courseAccessRepository.existsByUserAndCourseAndStatus(
                                user, course, CourseAccess.AccessStatus.APPROVED);

                if (!isAdmin && !hasAccess) {
                        throw new UnauthorizedException("You do not have access to this course");
                }

                List<ResourceResponseDto> resources = resourceService.getResourcesByCourse(course)
                                .stream()
                                .map(this::toDto)
                                .toList();

                return ResponseEntity.ok(resources);
        }

        @PreAuthorize("hasRole('ADMIN')")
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
                        video.setId(request.getVideoId());
                }

                Resource resource = Resource.builder()
                                .resourceUrl(request.getResourceUrl())
                                .type(Resource.ResourceType.valueOf(request.getType().toUpperCase()))
                                .build();

                Resource saved = resourceService.addResource(resource, course, video);

                return ResponseEntity.ok(toDto(saved));
        }

        @PreAuthorize("hasRole('ADMIN')")
        @DeleteMapping("/{resourceId}")
        public ResponseEntity<String> deleteResource(@PathVariable Long courseId,
                        @PathVariable Long resourceId) {
                Resource resource = resourceService.getResourceById(resourceId)
                                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

                if (!resource.getCourse().getId().equals(courseId)) {
                        throw new BadRequestException("Resource does not belong to this course");
                }

                resourceService.deleteResource(resourceId);
                return ResponseEntity.ok("Resource deleted successfully");
        }

        @PreAuthorize("hasRole('ADMIN')")
        @PutMapping("/{resourceId}")
        public ResponseEntity<ResourceResponseDto> updateResource(@PathVariable Long courseId,
                        @PathVariable Long resourceId,
                        @RequestBody ResourceRequestDto request) {
                Resource resource = resourceService.getResourceById(resourceId)
                                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

                if (!resource.getCourse().getId().equals(courseId)) {
                        throw new BadRequestException("Resource does not belong to this course");
                }

                if (request.getResourceUrl() != null) {
                        resource.setResourceUrl(request.getResourceUrl());
                }
                if (request.getType() != null) {
                        resource.setType(Resource.ResourceType.valueOf(request.getType().toUpperCase()));
                }

                Resource updated = resourceService.addResource(resource, resource.getCourse(), resource.getVideo());

                return ResponseEntity.ok(toDto(updated));
        }

        // 🔹 Utility mapper
        private ResourceResponseDto toDto(Resource resource) {
                return new ResourceResponseDto(
                                resource.getId(),
                                resource.getResourceUrl(),
                                resource.getType().name(),
                                resource.getCourse().getId(),
                                resource.getVideo() != null ? resource.getVideo().getId() : null);
        }
}
