package com.zebra.lms.lms_backend.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.repository.CourseAccessRepository;
import com.zebra.lms.lms_backend.service.CourseAccessService;

@Service
public class CourseAccessServiceImpl implements CourseAccessService {

    private final CourseAccessRepository courseAccessRepository;

    public CourseAccessServiceImpl(CourseAccessRepository courseAccessRepository) {
        this.courseAccessRepository = courseAccessRepository;
    }

    @Override
    public CourseAccess requestAccess(User user, Course course) {
        // Prevent duplicate pending requests
        if (courseAccessRepository.existsByUserAndCourseAndStatus(user, course, CourseAccess.AccessStatus.PENDING)) {
            throw new RuntimeException("Access request already pending for this course.");
        }
        CourseAccess access = CourseAccess.builder()
                .user(user)
                .course(course)
                .status(CourseAccess.AccessStatus.PENDING)
                .build();
        return courseAccessRepository.save(access);
    }

    @Override
    public CourseAccess approveAccess(Long accessId) {
        return courseAccessRepository.findById(accessId)
                .map(access -> {
                    access.setStatus(CourseAccess.AccessStatus.APPROVED);
                    access.setApprovedAt(java.time.LocalDateTime.now());
                    return courseAccessRepository.save(access);
                })
                .orElseThrow(() -> new RuntimeException("CourseAccess not found"));
    }

    @Override
    public CourseAccess rejectAccess(Long accessId) {
        return courseAccessRepository.findById(accessId)
                .map(access -> {
                    access.setStatus(CourseAccess.AccessStatus.REJECTED);
                    return courseAccessRepository.save(access);
                })
                .orElseThrow(() -> new RuntimeException("CourseAccess not found"));
    }

    @Override
    public CourseAccess revokeAccess(Long accessId) {
        return courseAccessRepository.findById(accessId)
                .map(access -> {
                    access.setStatus(CourseAccess.AccessStatus.REVOKED);
                    return courseAccessRepository.save(access);
                })
                .orElseThrow(() -> new RuntimeException("CourseAccess not found"));
    }

    @Override
    public List<CourseAccess> getAccessByUser(User user) {
        return courseAccessRepository.findByUser(user);
    }

    @Override
    public List<CourseAccess> getAccessByCourse(Course course) {
        return courseAccessRepository.findByCourse(course);
    }

    @Override
    public Optional<CourseAccess> getAccessByUserAndCourse(User user, Course course) {
        return courseAccessRepository.findByUserAndCourse(user, course);
    }
}
