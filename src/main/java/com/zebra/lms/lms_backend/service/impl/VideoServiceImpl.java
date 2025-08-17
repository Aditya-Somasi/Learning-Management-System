package com.zebra.lms.lms_backend.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.Video;
import com.zebra.lms.lms_backend.repository.VideoRepository;
import com.zebra.lms.lms_backend.service.VideoService;

@Service
public class VideoServiceImpl implements VideoService {

    private final VideoRepository videoRepository;

    public VideoServiceImpl(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    @Override
    public Video addVideoToCourse(Video video, Course course) {
        video.setCourse(course);
        return videoRepository.save(video);
    }

    @Override
    public List<Video> getVideosByCourse(Course course) {
        return videoRepository.findByCourse(course);
    }

    @Override
    public List<Video> getVideosByCourseId(Long courseId) {
        return videoRepository.findByCourseIdOrderByPositionAsc(courseId);
    }

    @Override
    public Optional<Video> getVideoById(Long id) {
        return videoRepository.findById(id);
    }

    @Override
    public Video updateVideo(Long id, Video videoDetails) {
        return videoRepository.findById(id)
                .map(video -> {
                    video.setTitle(videoDetails.getTitle());
                    video.setVideoUrl(videoDetails.getVideoUrl());
                    video.setDuration(videoDetails.getDuration());
                    video.setPosition(videoDetails.getPosition());
                    video.setPreview(videoDetails.isPreview());
                    return videoRepository.save(video);
                })
                .orElseThrow(() -> new RuntimeException("Video not found"));
    }

    @Override
    public void deleteVideo(Long id) {
        videoRepository.deleteById(id);
    }
}
