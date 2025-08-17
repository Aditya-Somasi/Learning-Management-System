package com.zebra.lms.lms_backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseAccessRequestDto {
    private Long courseId;
    private Long userId; // can be inferred from auth, but useful for admin workflows
}
