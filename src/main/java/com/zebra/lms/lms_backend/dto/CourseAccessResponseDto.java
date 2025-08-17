package com.zebra.lms.lms_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CourseAccessResponseDto {
    private Long id;
    private Long courseId;
    private Long userId;
    private String status; // PENDING, APPROVED, REJECTED, REVOKED
}
