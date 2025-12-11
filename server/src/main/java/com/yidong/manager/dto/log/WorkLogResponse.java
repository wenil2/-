package com.yidong.manager.dto.log;

import com.yidong.manager.dto.auth.ProfileResponse;

import java.time.LocalDate;
import java.util.List;

public record WorkLogResponse(
        Integer id,
        ProfileResponse employee,
        String userFullName,
        LocalDate workDate,
        String summaryStatus,
        List<WorkEntryResponse> entries
) {
}
