package com.zebra.lms.lms_backend.service;

import java.util.List;
import java.util.Optional;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.CourseAccess;
import com.zebra.lms.lms_backend.entity.User;

public interface CourseAccessService {
    CourseAccess requestAccess(User user, Course course);
    CourseAccess approveAccess(Long accessId);
    CourseAccess rejectAccess(Long accessId);
    CourseAccess revokeAccess(Long accessId);
    List<CourseAccess> getAccessByUser(User user);
    List<CourseAccess> getAccessByCourse(Course course);
    Optional<CourseAccess> getAccessByUserAndCourse(User user, Course course);
}
