package com.zebra.lms.lms_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ResourceResponseDto {
    private Long id;
    private String resourceUrl;
    private String type;
    private Long courseId;
    private Long videoId; // optional
}
