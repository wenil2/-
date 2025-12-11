package com.yidong.manager.dto.log;

import java.time.LocalTime;

public record WorkEntryResponse(
        Integer id,
        String locationLabel,
        Double latitude,
        Double longitude,
        String project,
        String content,
        LocalTime startTime,
        LocalTime endTime,
        String progressNote
) {
}
