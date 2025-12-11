package com.yidong.manager.dto.task;

import com.yidong.manager.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateRequest(
        @NotNull TaskStatus status,
        String progressNote
) {
}
