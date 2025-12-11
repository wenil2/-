package com.yidong.manager.controller;

import com.yidong.manager.dto.notification.NotificationResponse;
import com.yidong.manager.dto.notification.ReminderRequest;
import com.yidong.manager.security.UserPrincipal;
import com.yidong.manager.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationResponse> myNotifications(@AuthenticationPrincipal UserPrincipal principal) {
        return notificationService.forEmployee(principal.id());
    }

    @PostMapping("/remind")
    @PreAuthorize("hasRole('ADMIN')")
    public List<NotificationResponse> remind(@Valid @RequestBody ReminderRequest request) {
        return notificationService.remind(request);
    }
}
