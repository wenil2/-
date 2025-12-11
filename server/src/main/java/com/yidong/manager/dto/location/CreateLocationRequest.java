package com.yidong.manager.dto.location;

import jakarta.validation.constraints.NotBlank;

public record CreateLocationRequest(
    @NotBlank(message = "地点名称不能为空")
    String name,
    Integer parentId,
    String level,
    Double latitude,
    Double longitude,
    Integer displayOrder
) {}
