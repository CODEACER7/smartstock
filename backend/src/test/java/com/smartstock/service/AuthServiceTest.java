package com.smartstock.service;

import com.smartstock.dto.request.LoginRequest;
import com.smartstock.dto.response.JwtAuthResponse;
import com.smartstock.entity.Role;
import com.smartstock.entity.User;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.UserRepository;
import com.smartstock.security.JwtTokenProvider;
import com.smartstock.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    private JwtTokenProvider tokenProvider;
    private EntityMapper entityMapper;
    private AuthServiceImpl authService;

    private User testUser;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(tokenProvider, "jwtSecret", "9a2f8c4e6b1d3a5f7e9c2b4a6d8f1e3c5a7b9d2e4f6a8c0b2d4e6f8a0c2b4e6f");
        ReflectionTestUtils.setField(tokenProvider, "jwtExpirationDate", 86400000L);

        entityMapper = new EntityMapper();
        authService = new AuthServiceImpl(authenticationManager, userRepository, tokenProvider, entityMapper);

        testUser = User.builder()
                .id(1L)
                .username("admin")
                .password("encoded_pass")
                .fullName("System Administrator")
                .email("admin@smartstock.com")
                .role(Role.ROLE_ADMIN)
                .active(true)
                .build();

        loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("admin123");
    }

    @Test
    @DisplayName("Login - Success")
    void testLogin_Success() {
        Authentication auth = new UsernamePasswordAuthenticationToken("admin", "admin123");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));

        JwtAuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals("admin", response.getUser().getUsername());

        verify(authenticationManager, times(1)).authenticate(any());
        verify(userRepository, times(1)).findByUsername("admin");
    }

    @Test
    @DisplayName("Login - Invalid Credentials Throws Exception")
    void testLogin_InvalidCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
        verify(userRepository, never()).findByUsername(anyString());
    }
}
