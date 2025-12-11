package com.yidong.manager.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record TaskRequest(
        @NotNull Integer assigneeId,
        @NotBlank String title,
        String description,
        LocalDate dueDate,
        String priority
) {
}
