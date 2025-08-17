package com.zebra.lms.lms_backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VideoRequestDto {
    private String title;
    private String videoUrl; 
    private String duration;
    private Integer position; 
    private boolean preview;
}
