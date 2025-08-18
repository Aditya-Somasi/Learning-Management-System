package com.zebra.lms.lms_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.Resource;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.entity.UserResourceProgress;

public interface UserResourceProgressRepository extends JpaRepository<UserResourceProgress, Long> {

    Optional<UserResourceProgress> findByUserAndResource(User user, Resource resource);

    List<UserResourceProgress> findByUserAndResource_Course(User user, Course course);

}
