package com.yidong.manager.service;

import com.yidong.manager.dto.location.CreateLocationRequest;
import com.yidong.manager.dto.location.LocationResponse;
import com.yidong.manager.entity.Location;
import com.yidong.manager.mapper.LocationMapper;
import com.yidong.manager.repository.LocationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;

    @Transactional(readOnly = true)
    public List<LocationResponse> findAll() {
        return locationRepository.findByActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(locationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> findByLevel(String level) {
        return locationRepository.findByLevelAndActiveTrue(level)
                .stream()
                .map(locationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> search(String keyword) {
        return locationRepository.searchByKeyword(keyword)
                .stream()
                .map(locationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> findChildren(Integer parentId) {
        return locationRepository.findByParentIdAndActiveTrue(parentId)
                .stream()
                .map(locationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LocationResponse findById(Integer id) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("地点不存在: " + id));
        return locationMapper.toResponse(location);
    }

    @Transactional
    public LocationResponse create(CreateLocationRequest request) {
        Location location = locationMapper.toEntity(request);
        Location saved = locationRepository.save(location);
        log.info("地点已创建: {}", saved.getName());
        return locationMapper.toResponse(saved);
    }

    @Transactional
    public LocationResponse update(Integer id, CreateLocationRequest request) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("地点不存在: " + id));

        locationMapper.updateEntity(request, location);
        Location updated = locationRepository.save(location);
        log.info("地点已更新: {}", updated.getName());
        return locationMapper.toResponse(updated);
    }

    @Transactional
    public void delete(Integer id) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("地点不存在: " + id));
        location.setActive(false);
        locationRepository.save(location);
        log.info("地点已删除(软删除): {}", location.getName());
    }
}
