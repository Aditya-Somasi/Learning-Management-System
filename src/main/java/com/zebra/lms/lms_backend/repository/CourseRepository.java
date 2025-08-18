package com.zebra.lms.lms_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.User;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByStatus(Course.Status status);

    List<Course> findByCreatedBy(User createdBy);

    List<Course> findByStatusAndTitleContainingIgnoreCaseOrStatusAndCategoryContainingIgnoreCase(
            Course.Status status1, String title,
            Course.Status status2, String category);
}
