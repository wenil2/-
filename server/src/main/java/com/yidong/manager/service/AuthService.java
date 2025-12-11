package com.yidong.manager.service;

import com.yidong.manager.dto.auth.LoginRequest;
import com.yidong.manager.dto.auth.LoginResponse;
import com.yidong.manager.dto.auth.ProfileResponse;
import com.yidong.manager.dto.auth.RegisterUserRequest;
import com.yidong.manager.entity.User;
import com.yidong.manager.exception.BadRequestException;
import com.yidong.manager.exception.ResourceNotFoundException;
import com.yidong.manager.mapper.UserMapper;
import com.yidong.manager.repository.UserRepository;
import com.yidong.manager.security.JwtService;
import com.yidong.manager.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(principal.getUsername(), Map.of(
                "uid", principal.id(),
                "role", principal.role()
        ));
        ProfileResponse profile = userMapper.toProfile(findById(principal.id()));
        return new LoginResponse(token, "Bearer", profile);
    }

    @Transactional
    public ProfileResponse registerUser(RegisterUserRequest request) {
        userRepository.findByUsername(request.username()).ifPresent(u -> {
            throw new BadRequestException("Username already exists");
        });
        User user = User.builder()
                .username(request.username())
                .password(request.password())
                .fullName(request.fullName())
                .phone(request.phone())
                .role(request.role())
                .enabled(true)
                .build();
        return userMapper.toProfile(userRepository.save(user));
    }

    public ProfileResponse profile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toProfile(user);
    }

    private User findById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
