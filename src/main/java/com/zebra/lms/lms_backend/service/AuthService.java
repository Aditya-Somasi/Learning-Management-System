package com.zebra.lms.lms_backend.service;

import com.zebra.lms.lms_backend.entity.User;

public interface AuthService {
    User register(User user);
    String login(String username, String password);
    void logout(String token);
    String getUserRole(String username);

}
