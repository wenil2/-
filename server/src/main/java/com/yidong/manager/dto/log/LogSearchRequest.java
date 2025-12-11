package com.yidong.manager.dto.log;

import jakarta.validation.constraints.Min;

import java.time.LocalDate;

public record LogSearchRequest(
        Integer employeeId,
        String phone,
        LocalDate dateFrom,
        LocalDate dateTo,
        String locationKeyword,
        @Min(0) int page,
        @Min(1) int size
) {
}
