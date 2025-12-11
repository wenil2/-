package com.yidong.manager.controller;

import com.yidong.manager.dto.auth.ProfileResponse;
import com.yidong.manager.dto.profile.UpdateProfileRequest;
import com.yidong.manager.security.UserPrincipal;
import com.yidong.manager.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse current(@AuthenticationPrincipal UserPrincipal principal) {
        return profileService.current(principal.id());
    }

    @PutMapping
    public ProfileResponse update(@AuthenticationPrincipal UserPrincipal principal,
                                  @Valid @RequestBody UpdateProfileRequest request) {
        return profileService.update(principal.id(), request);
    }

    @PostMapping("/avatar")
    public ProfileResponse uploadAvatar(@AuthenticationPrincipal UserPrincipal principal,
                                         @RequestParam("file") MultipartFile file) {
        return profileService.updateAvatar(principal.id(), file);
    }
}
