package com.zebra.lms.lms_backend.service;

import com.zebra.lms.lms_backend.entity.Resource;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.entity.UserResourceProgress;

public interface UserProgressService {

    UserResourceProgress markResourceCompleted(User user, Resource resource);

    double getCourseProgress(User user, Long courseId);
}
