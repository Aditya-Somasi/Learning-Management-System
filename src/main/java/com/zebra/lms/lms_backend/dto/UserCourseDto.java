package com.zebra.lms.lms_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserCourseDto {
    private Long courseId;
    private String title;
    private String description;
    private String category;
    private String level;
    private String language;
    private String thumbnailUrl;
    private String estimatedDuration;
    private String status; 
}
