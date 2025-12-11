package com.yidong.manager.mapper;

import com.yidong.manager.dto.log.WorkEntryResponse;
import com.yidong.manager.dto.log.WorkLogResponse;
import com.yidong.manager.entity.WorkEntry;
import com.yidong.manager.entity.WorkLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface WorkLogMapper {

    @Mapping(target = "employee", source = "user")
    @Mapping(target = "userFullName", source = "user.fullName")
    WorkLogResponse toResponse(WorkLog workLog);

    @Mapping(target = "project", source = "projectName")
    WorkEntryResponse toResponse(WorkEntry entry);
}
