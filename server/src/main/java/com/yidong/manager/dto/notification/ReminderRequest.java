package com.yidong.manager.dto.notification;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ReminderRequest(
        @NotEmpty List<Integer> employeeIds,
        String message
) {
}
