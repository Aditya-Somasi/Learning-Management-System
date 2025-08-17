package com.zebra.lms.lms_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.Resource;
import com.zebra.lms.lms_backend.entity.Video;

public interface ResourceRepository extends JpaRepository<Resource, Long> {

    List<Resource> findByCourse(Course course);

    List<Resource> findByVideo(Video video);
}
