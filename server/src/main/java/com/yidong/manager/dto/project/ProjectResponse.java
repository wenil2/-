package com.yidong.manager.dto.project;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProjectResponse(
        Integer id,
        String projectCode,
        String name,
        String status,
        String description,
        Integer managerId,
        String managerName,
        Integer createdById,
        String createdByName,
        String clientName,
        String priority,
        LocalDate startDate,
        LocalDate expectedEndDate,
        LocalDate actualEndDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Boolean active
) {
}
