package com.zebra.lms.lms_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findByCourse(Course course);

    List<Video> findByCourseIdOrderByPositionAsc(Long courseId);
}
