package com.zebra.lms.lms_backend.controller;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.zebra.lms.lms_backend.dto.VideoRequestDto;
import com.zebra.lms.lms_backend.dto.VideoResponseDto;
import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.entity.Video;
import com.zebra.lms.lms_backend.exception.BadRequestException;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.exception.UnauthorizedException;
import com.zebra.lms.lms_backend.repository.CourseAccessRepository;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.VideoService;

@RestController
@RequestMapping("/api/v1/courses/{courseId}/videos")
public class VideoController {

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("mp4","mov","mkv","webm","avi","m4v");

    private final VideoService videoService;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseAccessRepository courseAccessRepository;

    public VideoController(VideoService videoService,
                           CourseRepository courseRepository,
                           UserRepository userRepository,
                           CourseAccessRepository courseAccessRepository) {
        this.videoService = videoService;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.courseAccessRepository = courseAccessRepository;
    }

    @GetMapping
    public ResponseEntity<List<VideoResponseDto>> getVideos(@PathVariable Long courseId, Authentication auth) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        boolean hasAccess = isAdmin || courseAccessRepository.existsByUserAndCourseAndStatus(
                user, course, CourseAccess.AccessStatus.APPROVED);

        if (!hasAccess) {
            throw new UnauthorizedException("You do not have access to this course");
        }

        List<VideoResponseDto> videos = videoService.getVideosByCourse(course).stream()
                .map(this::toDto)
                .toList();

        return ResponseEntity.ok(videos);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<VideoResponseDto> addVideo(@PathVariable Long courseId,
                                                     @RequestBody VideoRequestDto request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (request.getTitle() == null || request.getVideoUrl() == null) {
            throw new BadRequestException("Title and videoUrl are required");
        }

        Video video = Video.builder()
                .title(request.getTitle())
                .videoUrl(request.getVideoUrl())
                .duration(request.getDuration())
                .position(request.getPosition())
                .isPreview(request.isPreview())
                .build();

        Video saved = videoService.addVideoToCourse(video, course);
        return ResponseEntity.ok(toDto(saved));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{videoId}")
    public ResponseEntity<VideoResponseDto> updateVideo(@PathVariable Long courseId,
                                                        @PathVariable Long videoId,
                                                        @RequestBody VideoRequestDto request) {
        // Ensure the video belongs to the given course without adding new service methods
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Video existing = videoService.getVideosByCourse(course).stream()
                .filter(v -> v.getId().equals(videoId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Video not found in this course"));

        // Partial update: only overwrite non-null fields
        Video toUpdate = Video.builder()
                .id(existing.getId())
                .title(request.getTitle() != null ? request.getTitle() : existing.getTitle())
                .videoUrl(request.getVideoUrl() != null ? request.getVideoUrl() : existing.getVideoUrl())
                .duration(request.getDuration() != null ? request.getDuration() : existing.getDuration())
                .position(request.getPosition() != null ? request.getPosition() : existing.getPosition())
                .isPreview(request.isPreview())
                .course(existing.getCourse())
                .build();

        Video updated = videoService.updateVideo(videoId, toUpdate);
        return ResponseEntity.ok(toDto(updated));
    }

    @DeleteMapping("/{videoId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteVideo(@PathVariable Long courseId, @PathVariable Long videoId) {
        // Ownership check (no new service methods)
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        boolean belongs = videoService.getVideosByCourse(course).stream()
                .anyMatch(v -> v.getId().equals(videoId));

        if (!belongs) {
            throw new ResourceNotFoundException("Video not found in this course");
        }

        videoService.deleteVideo(videoId);
        return ResponseEntity.ok("Video deleted successfully");
    }

    @PostMapping("/upload")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VideoResponseDto> uploadVideo(
            @PathVariable Long courseId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "duration", required = false) String duration,
            @RequestParam(value = "position", required = false) Integer position,
            @RequestParam(value = "isPreview", required = false, defaultValue = "false") boolean isPreview
    ) throws IOException {

        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String original = file.getOriginalFilename();
        if (original == null) {
            throw new BadRequestException("Invalid file name");
        }

        String ext = extensionOf(original);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BadRequestException("Unsupported video format: " + ext);
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        // uploads/videos
        String uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "videos";
        File dir = new File(uploadDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Unable to create upload directory");
        }

        String safeBase = sanitizeBaseName(stripExtension(original));
        String fileName = System.currentTimeMillis() + "_" + safeBase + "." + ext;
        File targetFile = new File(uploadDir, fileName);
        file.transferTo(targetFile);

        String videoUrl = "/stream/videos/" + fileName;

        Video video = Video.builder()
                .title(title)
                .videoUrl(videoUrl)
                .duration(duration)
                .position(position)
                .isPreview(isPreview)
                .course(course)
                .build();

        Video saved = videoService.addVideoToCourse(video, course);
        return ResponseEntity.ok(toDto(saved));
    }

    // ------- helpers -------

    private VideoResponseDto toDto(Video v) {
        return new VideoResponseDto(
                v.getId(),
                v.getTitle(),
                v.getVideoUrl(),
                v.getDuration(),
                v.getPosition(),
                v.isPreview(),
                v.getCourse().getId()
        );
    }

    private static String extensionOf(String name) {
        int i = name.lastIndexOf('.');
        String ext = (i >= 0) ? name.substring(i + 1) : "";
        return ext.toLowerCase(Locale.ROOT);
        }
    private static String stripExtension(String name) {
        int i = name.lastIndexOf('.');
        return (i >= 0) ? name.substring(0, i) : name;
    }
    private static String sanitizeBaseName(String base) {
        // keep letters, digits, dash, underscore; collapse others to '_'
        String cleaned = base.replaceAll("[^a-zA-Z0-9-_]", "_");
        // limit length a bit
        if (cleaned.length() > 80) {
            cleaned = cleaned.substring(0, 80);
        }
        return cleaned;
    }
}
