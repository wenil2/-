package com.yidong.manager.mapper;

import com.yidong.manager.dto.auth.ProfileResponse;
import com.yidong.manager.dto.user.UserSummaryResponse;
import com.yidong.manager.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    ProfileResponse toProfile(User user);
    UserSummaryResponse toSummary(User user);
}
