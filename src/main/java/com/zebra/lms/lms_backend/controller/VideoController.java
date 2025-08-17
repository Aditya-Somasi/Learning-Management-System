package com.zebra.lms.lms_backend.controller;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.springframework.http.ResponseEntity;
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
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.repository.CourseAccessRepository;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.VideoService;

@RestController
@RequestMapping("/api/v1/courses/{courseId}/videos")
public class VideoController {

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

                boolean hasAccess = courseAccessRepository.existsByUserAndCourseAndStatus(
                                user, course, CourseAccess.AccessStatus.APPROVED);

                if (!hasAccess) {
                        throw new ResourceNotFoundException("You do not have access to this course");
                }

                List<VideoResponseDto> videos = videoService.getVideosByCourse(course).stream()
                                .map(v -> new VideoResponseDto(
                                                v.getId(),
                                                v.getTitle(),
                                                v.getVideoUrl(),
                                                v.getDuration(),
                                                v.getPosition(),
                                                v.isPreview(),
                                                v.getCourse().getId()))
                                .toList();

                return ResponseEntity.ok(videos);
        }

        @PostMapping
        public ResponseEntity<VideoResponseDto> addVideo(@PathVariable Long courseId,
                        @RequestBody VideoRequestDto request) {
                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

                Video video = Video.builder()
                                .title(request.getTitle())
                                .videoUrl(request.getVideoUrl())
                                .duration(request.getDuration())
                                .position(request.getPosition())
                                .isPreview(request.isPreview())
                                .build();

                Video saved = videoService.addVideoToCourse(video, course);

                return ResponseEntity.ok(new VideoResponseDto(
                                saved.getId(),
                                saved.getTitle(),
                                saved.getVideoUrl(),
                                saved.getDuration(),
                                saved.getPosition(),
                                saved.isPreview(),
                                saved.getCourse().getId()));
        }

        @PutMapping("/{videoId}")
        public ResponseEntity<VideoResponseDto> updateVideo(@PathVariable Long courseId,
                        @PathVariable Long videoId,
                        @RequestBody VideoRequestDto request) {
                Video updated = videoService.updateVideo(videoId, Video.builder()
                                .title(request.getTitle())
                                .videoUrl(request.getVideoUrl())
                                .duration(request.getDuration())
                                .position(request.getPosition())
                                .isPreview(request.isPreview())
                                .build());

                return ResponseEntity.ok(new VideoResponseDto(
                                updated.getId(),
                                updated.getTitle(),
                                updated.getVideoUrl(),
                                updated.getDuration(),
                                updated.getPosition(),
                                updated.isPreview(),
                                updated.getCourse().getId()));
        }

        @DeleteMapping("/{videoId}")
        public ResponseEntity<String> deleteVideo(@PathVariable Long courseId, @PathVariable Long videoId) {
                videoService.deleteVideo(videoId);
                return ResponseEntity.ok("Video deleted successfully");
        }

        @PostMapping("/upload")
        public ResponseEntity<VideoResponseDto> uploadVideo(
                        @PathVariable Long courseId,
                        @RequestParam("file") MultipartFile file,
                        @RequestParam("title") String title,
                        @RequestParam(value = "duration", required = false) String duration,
                        @RequestParam(value = "position", required = false) Integer position,
                        @RequestParam(value = "isPreview", required = false, defaultValue = "false") boolean isPreview)
                        throws IOException {

                if (file.isEmpty()) {
                        return ResponseEntity.badRequest().build();
                }

                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

                String uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator
                                + "videos";
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                        dir.mkdirs();
                }

                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                String filePath = uploadDir + File.separator + fileName;
                File targetFile = new File(filePath);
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

                return ResponseEntity.ok(new VideoResponseDto(
                                saved.getId(),
                                saved.getTitle(),
                                saved.getVideoUrl(),
                                saved.getDuration(),
                                saved.getPosition(),
                                saved.isPreview(),
                                saved.getCourse().getId()));
        }

}
