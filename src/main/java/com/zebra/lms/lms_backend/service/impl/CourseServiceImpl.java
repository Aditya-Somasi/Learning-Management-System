package com.zebra.lms.lms_backend.service.impl;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.repository.CourseRepository;
import com.zebra.lms.lms_backend.service.CourseService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
                    course.setTitle(courseDetails.getTitle());
                    course.setDescription(courseDetails.getDescription());
                    course.setStatus(courseDetails.getStatus());
                    return courseRepository.save(course);
                })
                .orElseThrow(() -> new RuntimeException("Course not found"));
    }

    @Override
    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    @Override
    public Course updateCourseStatus(Long id, Course.Status status) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        course.setStatus(status);
        return courseRepository.save(course);
    }

}
