package com.zebra.lms.lms_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.entity.User;

public interface CourseAccessRepository extends JpaRepository<CourseAccess, Long> {

    List<CourseAccess> findByCourse(Course course);

    List<CourseAccess> findByUser(User user);

    Optional<CourseAccess> findByUserAndCourse(User user, Course course);

    boolean existsByUserAndCourseAndStatus(User user, Course course, CourseAccess.AccessStatus status);

    long countByCourseAndStatus(Course course, CourseAccess.AccessStatus status);

    long countByStatus(CourseAccess.AccessStatus status);

}
