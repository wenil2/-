package com.yidong.manager.dto.profile;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(min = 2, max = 150) String fullName,
        @Size(min = 5, max = 20) String phone,
        @Size(min = 6, max = 60) String password
) {
}
