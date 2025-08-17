package com.zebra.lms.lms_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class VideoResponseDto {
    private Long id;
    private String title;
    private String videoUrl;
    private String duration;
    private Integer position;
    private boolean preview;
    private Long courseId;
}
