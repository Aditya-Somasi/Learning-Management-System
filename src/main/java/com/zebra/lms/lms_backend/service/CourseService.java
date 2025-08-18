package com.zebra.lms.lms_backend.service;

import java.util.List;
import java.util.Optional;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.User;

public interface CourseService {
    Course createCourse(Course course, User admin);

    List<Course> getAllCourses();

    List<Course> getPublishedCourses();

    List<Course> getCoursesByAdmin(User admin);

    Optional<Course> getCourseById(Long id);

    Course updateCourse(Long id, Course courseDetails);

    void deleteCourse(Long id);

    Course updateCourseStatus(Long id, Course.Status status);

    List<Course> searchPublishedCourses(String query);
}
