package com.yidong.manager.dto.task;

import com.yidong.manager.dto.auth.ProfileResponse;
import com.yidong.manager.model.TaskStatus;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record TaskResponse(
        Integer id,
        ProfileResponse assignee,
        ProfileResponse createdBy,
        String title,
        String description,
        LocalDate dueDate,
        String priority,
        TaskStatus status,
        OffsetDateTime createdAt
) {
}
