package com.zebra.lms.lms_backend.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.service.CourseService;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public Course createCourse(Course course, User admin) {
        course.setCreatedBy(admin);
        return courseRepository.save(course);
    }

    @Override
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public List<Course> getPublishedCourses() {
        return courseRepository.findByStatus(Course.Status.PUBLISHED);
    }

    @Override
    public List<Course> getCoursesByAdmin(User admin) {
        return courseRepository.findByCreatedBy(admin);
    }

    @Override
    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    @Override
    public Course updateCourse(Long id, Course courseDetails) {
        return courseRepository.findById(id)
                .map(course -> {
                    
                    if (courseDetails.getTitle() != null) {
                        course.setTitle(courseDetails.getTitle());
                    }
                    if (courseDetails.getDescription() != null) {
                        course.setDescription(courseDetails.getDescription());
                    }
                    if (courseDetails.getCategory() != null) {
                        course.setCategory(courseDetails.getCategory());
                    }
                    if (courseDetails.getLevel() != null) {
                        course.setLevel(courseDetails.getLevel());
                    }
                    if (courseDetails.getLanguage() != null) {
                        course.setLanguage(courseDetails.getLanguage());
                    }
                    if (courseDetails.getThumbnailUrl() != null) {
                        course.setThumbnailUrl(courseDetails.getThumbnailUrl());
                    }
                    if (courseDetails.getEstimatedDuration() != null) {
                        course.setEstimatedDuration(courseDetails.getEstimatedDuration());
                    }
                    if (courseDetails.getStatus() != null) {
                        course.setStatus(courseDetails.getStatus());
                    }
                    return courseRepository.save(course);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }

    @Override
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }

    @Override
    public Course updateCourseStatus(Long id, Course.Status status) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        course.setStatus(status);
        return courseRepository.save(course);
    }

    @Override
    public List<Course> searchPublishedCourses(String query) {
        
        return courseRepository.findByStatusAndTitleContainingIgnoreCaseOrStatusAndCategoryContainingIgnoreCase(
                Course.Status.PUBLISHED, query,
                Course.Status.PUBLISHED, query);
    }

}
