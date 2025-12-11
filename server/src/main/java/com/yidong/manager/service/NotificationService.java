package com.yidong.manager.service;

import com.yidong.manager.dto.notification.NotificationResponse;
import com.yidong.manager.dto.notification.ReminderRequest;
import com.yidong.manager.entity.Notification;
import com.yidong.manager.entity.User;
import com.yidong.manager.exception.ResourceNotFoundException;
import com.yidong.manager.model.NotificationType;
import com.yidong.manager.repository.NotificationRepository;
import com.yidong.manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public List<NotificationResponse> remind(ReminderRequest request) {
        return request.employeeIds().stream()
                .map(this::fetchUser)
                .map(user -> notificationRepository.save(Notification.builder()
                        .recipient(user)
                        .type(NotificationType.REMIND_REPORT)
                        .payload(request.message())
                        .readFlag(false)
                        .createdAt(OffsetDateTime.now())
                        .build()))
                .map(this::toResponse)
                .toList();
    }

    public List<NotificationResponse> forEmployee(Integer userId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getPayload(),
                notification.isReadFlag(),
                notification.getCreatedAt()
        );
    }

    @Transactional
    public void notifyTaskAssignment(User assignee, com.yidong.manager.entity.Task task) {
        notificationRepository.save(Notification.builder()
                .recipient(assignee)
                .type(NotificationType.TASK_ASSIGN)
                .payload("收到任务：" + task.getTitle())
                .readFlag(false)
                .createdAt(OffsetDateTime.now())
                .build());
    }

    private User fetchUser(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
