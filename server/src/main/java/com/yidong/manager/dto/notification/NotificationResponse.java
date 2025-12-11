package com.yidong.manager.dto.notification;

import com.yidong.manager.model.NotificationType;

import java.time.OffsetDateTime;

public record NotificationResponse(
        Integer id,
        NotificationType type,
        String payload,
        boolean read,
        OffsetDateTime createdAt
) {
}
