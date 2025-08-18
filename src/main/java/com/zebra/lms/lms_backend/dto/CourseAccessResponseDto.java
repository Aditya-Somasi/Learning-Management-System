package com.zebra.lms.lms_backend.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CourseAccessResponseDto {
    private Long accessId;
    private Long courseId;
    private Long userId;
    private String title;
    private String description;
    private String category;
    private String level;
    private String language;
    private String thumbnailUrl;
    private String estimatedDuration;
    private String status;
    private LocalDateTime requestedAt;
    private LocalDateTime approvedAt;
}
