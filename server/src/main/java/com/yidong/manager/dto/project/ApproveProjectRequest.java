package com.yidong.manager.dto.project;

import jakarta.validation.constraints.NotNull;

public record ApproveProjectRequest(
        @NotNull(message = "必须指定审批结果")
        Boolean approved,

        String reason
) {
}
