package com.yidong.manager.controller;

import com.yidong.manager.dto.auth.LoginRequest;
import com.yidong.manager.dto.auth.LoginResponse;
import com.yidong.manager.dto.auth.ProfileResponse;
import com.yidong.manager.dto.auth.RegisterUserRequest;
import com.yidong.manager.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register-admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ProfileResponse register(@Valid @RequestBody RegisterUserRequest request) {
        return authService.registerUser(request);
    }

    @GetMapping("/me")
    public ProfileResponse me(@AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails principal) {
        return authService.profile(principal.getUsername());
    }
}
