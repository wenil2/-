package com.yidong.manager.mapper;

import com.yidong.manager.dto.task.TaskResponse;
import com.yidong.manager.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface TaskMapper {

    @Mapping(target = "assignee", source = "assignee")
    @Mapping(target = "createdBy", source = "createdBy")
    TaskResponse toResponse(Task task);
}
