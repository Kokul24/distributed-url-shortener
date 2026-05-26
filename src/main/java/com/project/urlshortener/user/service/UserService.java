package com.project.urlshortener.user.service;

import com.project.urlshortener.dto.user.UserResponse;

public interface UserService {

    UserResponse getCurrentUser(String email);
}
