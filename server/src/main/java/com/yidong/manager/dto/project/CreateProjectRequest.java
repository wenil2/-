package com.yidong.manager.dto.project;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record CreateProjectRequest(
        @NotBlank(message = "项目名称不能为空")
        String name,

        String description,

        Integer managerId,

        String clientName,

        String priority,  // LOW, MEDIUM, HIGH

        LocalDate startDate,

        LocalDate expectedEndDate
) {
}
