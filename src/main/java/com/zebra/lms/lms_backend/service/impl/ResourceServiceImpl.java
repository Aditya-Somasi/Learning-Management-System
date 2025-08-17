package com.zebra.lms.lms_backend.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.zebra.lms.lms_backend.entity.Course;
import com.zebra.lms.lms_backend.entity.Resource;
import com.zebra.lms.lms_backend.entity.Video;
import com.zebra.lms.lms_backend.repository.ResourceRepository;
import com.zebra.lms.lms_backend.service.ResourceService;

@Service
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceServiceImpl(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    @Override
    public Resource addResource(Resource resource, Course course, Video video) {
        resource.setCourse(course);
        resource.setVideo(video);
        return resourceRepository.save(resource);
    }

    @Override
    public List<Resource> getResourcesByCourse(Course course) {
        return resourceRepository.findByCourse(course);
    }

    @Override
    public List<Resource> getResourcesByVideo(Video video) {
        return resourceRepository.findByVideo(video);
    }

    @Override
    public Optional<Resource> getResourceById(Long id) {
        return resourceRepository.findById(id);
    }

    @Override
    public void deleteResource(Long id) {
        resourceRepository.deleteById(id);
    }
}
