package com.yidong.manager.dto.common;

public record PageMetadata(
        long totalElements,
        int totalPages,
        int page,
        int size
) {
}
