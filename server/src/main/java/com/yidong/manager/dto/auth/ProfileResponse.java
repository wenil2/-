package com.yidong.manager.dto.auth;

import com.yidong.manager.model.Role;

public record ProfileResponse(
        Integer id,
        String username,
        String fullName,
        String phone,
        Role role,
        String avatarUrl
) {
}
