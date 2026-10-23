package com.smartstock.service;

import com.smartstock.dto.request.RegisterUserRequest;
import com.smartstock.dto.request.UpdateUserRequest;
import com.smartstock.dto.response.UserDto;
import com.smartstock.entity.Role;

import java.util.List;

public interface UserService {
    UserDto createUser(RegisterUserRequest request);
    UserDto updateUser(Long id, UpdateUserRequest request);
    UserDto getUserById(Long id);
    List<UserDto> getAllUsers();
    List<UserDto> searchUsers(String query);
    void updateUserStatus(Long id, boolean active);
    void updateUserRole(Long id, Role role);
}
