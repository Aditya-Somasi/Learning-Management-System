package com.zebra.lms.lms_backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VideoRequestDto {
    private String title;
    private String videoUrl; // file path or cloud URL
    private String duration;
    private Integer position; // ordering inside course
    private boolean preview;
}
