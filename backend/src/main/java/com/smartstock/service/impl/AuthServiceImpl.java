package com.smartstock.service.impl;

import com.smartstock.dto.request.LoginRequest;
import com.smartstock.dto.response.JwtAuthResponse;
import com.smartstock.dto.response.UserDto;
import com.smartstock.entity.User;
import com.smartstock.exception.ResourceNotFoundException;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.UserRepository;
import com.smartstock.security.JwtTokenProvider;
import com.smartstock.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;
    private final EntityMapper entityMapper;

    public AuthServiceImpl(AuthenticationManager authenticationManager, UserRepository userRepository, JwtTokenProvider tokenProvider, EntityMapper entityMapper) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
        this.entityMapper = entityMapper;
    }

    @Override
    public JwtAuthResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);

        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", loginRequest.getUsername()));

        return JwtAuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .user(entityMapper.toUserDto(user))
                .build();
    }

    @Override
    public UserDto getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return entityMapper.toUserDto(user);
    }
}
