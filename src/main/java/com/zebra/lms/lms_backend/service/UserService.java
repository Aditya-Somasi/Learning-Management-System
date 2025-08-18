package com.zebra.lms.lms_backend.service;

import java.util.List;
import java.util.Optional;

import com.zebra.lms.lms_backend.dto.RegisterAdminRequestDto;
import com.zebra.lms.lms_backend.dto.UserRegistrationDto;
import com.zebra.lms.lms_backend.entity.User;

public interface UserService {
    List<User> getAllUsers();
    Optional<User> getUserById(Long id);
    Optional<User> getUserByUsername(String username);
    void deleteUserById(Long id);
    User registerUser(UserRegistrationDto request);
    User registerAdmin(RegisterAdminRequestDto request);

}
