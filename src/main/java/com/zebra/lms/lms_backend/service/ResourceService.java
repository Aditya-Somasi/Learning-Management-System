package com.zebra.lms.lms_backend.service;

import java.util.List;
import java.util.Optional;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.Resource;
import com.zebra.lms.lms_backend.entity.Video;

public interface ResourceService {
    Resource addResource(Resource resource, Course course, Video video);
    List<Resource> getResourcesByCourse(Course course);
    List<Resource> getResourcesByVideo(Video video);
    Optional<Resource> getResourceById(Long id);
    void deleteResource(Long id);
}
