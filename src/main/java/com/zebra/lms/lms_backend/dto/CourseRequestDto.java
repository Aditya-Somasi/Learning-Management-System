package com.zebra.lms.lms_backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseRequestDto {
    private String title;
    private String description;
    private String category;
    private String level;
    private String language;
    private String thumbnailUrl;
    private String estimatedDuration;
    private String status; // DRAFT, PUBLISHED, ARCHIVED
}
