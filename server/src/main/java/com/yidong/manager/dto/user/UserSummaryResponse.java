package com.yidong.manager.dto.user;

import com.yidong.manager.model.Role;

public record UserSummaryResponse(
        Integer id,
        String username,
        String fullName,
        String phone,
        Role role,
        boolean enabled,
        String avatarUrl
) {
}
