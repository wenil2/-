package com.yidong.manager.dto.log;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateLogRequest(
        @NotNull LocalDate workDate,
        @Valid List<WorkEntryRequest> entries
) {
}
