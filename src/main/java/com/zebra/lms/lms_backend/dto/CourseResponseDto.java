package com.zebra.lms.lms_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CourseResponseDto {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String level;
    private String language;
    private String thumbnailUrl;
    private String estimatedDuration;
    private String status;
    private String createdBy;
}
