package com.zebra.lms.lms_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class DashboardStatsDto {
    private long totalCourses;
    private long totalUsers;
    private long pendingRequests;
    private long approvedUsers;
}
