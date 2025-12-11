package com.yidong.manager.mapper;

import com.yidong.manager.dto.location.CreateLocationRequest;
import com.yidong.manager.dto.location.LocationResponse;
import com.yidong.manager.entity.Location;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface LocationMapper {

    LocationResponse toResponse(Location location);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    Location toEntity(CreateLocationRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(CreateLocationRequest request, @MappingTarget Location location);
}
