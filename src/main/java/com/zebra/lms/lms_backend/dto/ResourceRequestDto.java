package com.zebra.lms.lms_backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceRequestDto {
    private String resourceUrl;
    private String type;
    private Long videoId;
}
