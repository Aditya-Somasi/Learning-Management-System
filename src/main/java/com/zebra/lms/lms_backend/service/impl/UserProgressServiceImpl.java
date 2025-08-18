package com.zebra.lms.lms_backend.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.Resource;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.entity.UserResourceProgress;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.repository.ResourceRepository;
import com.zebra.lms.lms_backend.repository.UserResourceProgressRepository;
import com.zebra.lms.lms_backend.service.UserProgressService;

@Service
public class UserProgressServiceImpl implements UserProgressService {

    private final UserResourceProgressRepository progressRepository;
    private final ResourceRepository resourceRepository;
    private final CourseRepository courseRepository;

    public UserProgressServiceImpl(UserResourceProgressRepository progressRepository,
                                   ResourceRepository resourceRepository,
                                   CourseRepository courseRepository) {
        this.progressRepository = progressRepository;
        this.resourceRepository = resourceRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public UserResourceProgress markResourceCompleted(User user, Resource resource) {
        return progressRepository.findByUserAndResource(user, resource)
                .orElseGet(() -> {
                    UserResourceProgress progress = UserResourceProgress.builder()
                            .user(user)
                            .resource(resource)
                            .completed(true)
                            .build();
                    return progressRepository.save(progress);
                });
    }

    @Override
    public double getCourseProgress(User user, Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));

        List<Resource> resources = resourceRepository.findByCourse(course);
        if (resources.isEmpty()) return 0;

        List<UserResourceProgress> completed = progressRepository.findByUserAndResource_Course(user, course);

        return (completed.size() * 100.0) / resources.size();
    }
}
