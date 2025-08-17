package com.zebra.lms.lms_backend.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.repository.CourseAccessRepository;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.repository.ResourceRepository;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.AdminService;

@Service
public class AdminServiceImpl implements AdminService {

    private final CourseRepository courseRepository;
    private final CourseAccessRepository courseAccessRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;

    public AdminServiceImpl(CourseRepository courseRepository,
                            CourseAccessRepository courseAccessRepository,
                            ResourceRepository resourceRepository,
                            UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.courseAccessRepository = courseAccessRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCourses", courseRepository.count());
        stats.put("totalUsers", userRepository.count());
        stats.put("pendingRequests", courseAccessRepository.countByCourseAndStatus(null, CourseAccess.AccessStatus.PENDING));
        stats.put("approvedUsers", courseAccessRepository.countByCourseAndStatus(null, CourseAccess.AccessStatus.APPROVED));
        stats.put("uploadedResources", resourceRepository.count());
        return stats;
    }
}
