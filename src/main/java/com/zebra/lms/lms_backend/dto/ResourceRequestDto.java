package com.zebra.lms.lms_backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceRequestDto {
    private String resourceUrl; // file storage path / cloud URL
    private String type;        // PDF, PPT, ZIP, DOCX, OTHER
    private Long videoId;       // optional (null if resource is course-level)
}
