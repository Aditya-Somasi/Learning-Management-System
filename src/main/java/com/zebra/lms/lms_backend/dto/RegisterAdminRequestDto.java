package com.zebra.lms.lms_backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterAdminRequestDto {
    private String username;
    private String email;
    private String password;
}
