package com.zebra.lms.lms_backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zebra.lms.lms_backend.dto.CourseAccessResponseDto;
import com.zebra.lms.lms_backend.dto.RegisterAdminRequestDto;
import com.zebra.lms.lms_backend.dto.UserDto;
import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.entity.Resource;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.repository.ResourceRepository;
import com.zebra.lms.lms_backend.service.CourseAccessService;
import com.zebra.lms.lms_backend.service.UserProgressService;
import com.zebra.lms.lms_backend.service.UserService;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final CourseAccessService courseAccessService;
    private final UserProgressService userProgressService;
    private final ResourceRepository resourceRepository;

    public UserController(UserService userService, CourseAccessService courseAccessService,
            UserProgressService userProgressService, ResourceRepository resourceRepository) {
        this.userService = userService;
        this.courseAccessService = courseAccessService;
        this.userProgressService = userProgressService;
        this.resourceRepository = resourceRepository;
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers().stream()
                .map(u -> new UserDto(
                        u.getId(),
                        u.getUsername(),
                        u.getEmail(),
                        u.getRole().name()))
                .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getMyProfile(Authentication authentication) {
        String username = authentication.getName();

        User user = userService.getUserByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return ResponseEntity.ok(new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()));
    }

    /**
     * ✅ New endpoint: List approved courses for the logged-in user
     */

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    @GetMapping("/me/courses")
    public ResponseEntity<List<CourseAccessResponseDto>> getMyCourses(Authentication authentication) {
        String username = authentication.getName();

        User user = userService.getUserByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<CourseAccessResponseDto> courses = courseAccessService.getAccessByUser(user).stream()
                .filter(ca -> ca.getStatus() == CourseAccess.AccessStatus.APPROVED
                        || ca.getStatus() == CourseAccess.AccessStatus.PENDING)
                .map(ca -> new CourseAccessResponseDto(
                        ca.getId(),
                        ca.getCourse().getId(),
                        ca.getUser().getId(),
                        ca.getCourse().getTitle(),
                        ca.getCourse().getDescription(),
                        ca.getCourse().getCategory(),
                        ca.getCourse().getLevel(),
                        ca.getCourse().getLanguage(),
                        ca.getCourse().getThumbnailUrl(),
                        ca.getCourse().getEstimatedDuration(),
                        ca.getStatus().name(),
                        ca.getRequestedAt(),
                        ca.getApprovedAt()))
                .toList();

        return ResponseEntity.ok(courses);
    }

    @GetMapping("/debug-auth")
    public ResponseEntity<?> debugAuth(Authentication auth) {
        return ResponseEntity.ok(auth.getAuthorities());
    }

    @PostMapping("/admin/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> createAdmin(@RequestBody RegisterAdminRequestDto request) {
        User admin = userService.registerAdmin(request);
        return ResponseEntity.ok(new UserDto(
                admin.getId(),
                admin.getUsername(),
                admin.getEmail(),
                admin.getRole().name()));
    }

    @GetMapping("/me/courses/{courseId}/progress")
    public ResponseEntity<?> getCourseProgress(@PathVariable Long courseId, Authentication authentication) {
        User user = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        double progress = userProgressService.getCourseProgress(user, courseId);
        return ResponseEntity.ok(Map.of("courseId", courseId, "progress", progress));
    }

    @PostMapping("/me/resources/{resourceId}/complete")
    public ResponseEntity<?> markResourceCompleted(@PathVariable Long resourceId, Authentication authentication) {
        User user = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        userProgressService.markResourceCompleted(user, resource);
        return ResponseEntity.ok(Map.of("resourceId", resourceId, "completed", true));
    }

}
