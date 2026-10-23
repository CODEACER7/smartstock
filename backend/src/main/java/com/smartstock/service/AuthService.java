package com.smartstock.service;

import com.smartstock.dto.request.LoginRequest;
import com.smartstock.dto.response.JwtAuthResponse;
import com.smartstock.dto.response.UserDto;

public interface AuthService {
    JwtAuthResponse login(LoginRequest loginRequest);
    UserDto getCurrentUser(String username);
}
