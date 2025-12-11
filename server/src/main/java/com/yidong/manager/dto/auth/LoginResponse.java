package com.yidong.manager.dto.auth;

public record LoginResponse(
        String accessToken,
        String tokenType,
        ProfileResponse profile
) {
}
