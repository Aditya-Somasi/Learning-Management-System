package com.zebra.lms.lms_backend.service;

import java.util.List;
import java.util.Optional;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.Video;

public interface VideoService {
    Video addVideoToCourse(Video video, Course course);
    List<Video> getVideosByCourse(Course course);
    List<Video> getVideosByCourseId(Long courseId);
    Optional<Video> getVideoById(Long id);
    Video updateVideo(Long id, Video videoDetails);
    void deleteVideo(Long id);
}
