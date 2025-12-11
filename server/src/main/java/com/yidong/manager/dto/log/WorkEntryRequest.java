package com.yidong.manager.dto.log;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record WorkEntryRequest(
        @NotBlank String locationLabel,
        Double latitude,
        Double longitude,
        @NotBlank String project,
        @NotBlank String content,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        String progressNote
) {
}
