package com.yidong.manager.dto.location;

public record LocationResponse(
    Integer id,
    String name,
    Integer parentId,
    String level,
    Double latitude,
    Double longitude,
    Boolean active,
    Integer displayOrder
) {}
