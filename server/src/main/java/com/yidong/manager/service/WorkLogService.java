package com.yidong.manager.service;

import com.yidong.manager.dto.log.CreateLogRequest;
import com.yidong.manager.dto.log.LogSearchRequest;
import com.yidong.manager.dto.log.WorkLogResponse;
import com.yidong.manager.entity.User;
import com.yidong.manager.entity.WorkEntry;
import com.yidong.manager.entity.WorkLog;
import com.yidong.manager.exception.BadRequestException;
import com.yidong.manager.exception.ResourceNotFoundException;
import com.yidong.manager.mapper.WorkLogMapper;
import com.yidong.manager.repository.UserRepository;
import com.yidong.manager.repository.WorkLogRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkLogService {

    private final WorkLogRepository workLogRepository;
    private final UserRepository userRepository;
    private final WorkLogMapper workLogMapper;

    @Transactional
    public WorkLogResponse createOrUpdate(Integer userId, CreateLogRequest request) {
        User user = getUser(userId);
        WorkLog log = workLogRepository.findByUserIdAndWorkDate(userId, request.workDate())
                .orElseGet(() -> WorkLog.builder().user(user).workDate(request.workDate()).summaryStatus("OPEN").build());
        log.getEntries().clear();
        if (request.entries() != null) {
            request.entries().forEach(entry -> {
                WorkEntry workEntry = WorkEntry.builder()
                        .workLog(log)
                        .locationLabel(entry.locationLabel())
                        .latitude(entry.latitude())
                        .longitude(entry.longitude())
                        .projectName(entry.project())
                        .content(entry.content())
                        .startTime(entry.startTime())
                        .endTime(entry.endTime())
                        .progressNote(entry.progressNote())
                        .build();
                log.getEntries().add(workEntry);
            });
        }
        return workLogMapper.toResponse(workLogRepository.save(log));
    }

    public Page<WorkLogResponse> search(LogSearchRequest request) {
        PageRequest page = PageRequest.of(request.page(), request.size());
        return workLogRepository.search(
            request.employeeId(),
            request.phone(),
            request.dateFrom(),
            request.dateTo(),
            request.locationKeyword(),
            page
        ).map(workLogMapper::toResponse);
    }

    public Page<WorkLogResponse> searchSelf(Integer userId, int page, int size) {
        if (userId == null) {
            throw new BadRequestException("User id is required");
        }
        PageRequest pageRequest = PageRequest.of(Math.max(0, page), Math.max(1, size));
        return workLogRepository.search(userId, null, null, null, null, pageRequest)
                .map(workLogMapper::toResponse);
    }

    public WorkLogResponse getDaily(Integer userId, java.time.LocalDate date) {
        WorkLog log = workLogRepository.findByUserIdAndWorkDate(userId, date)
                .orElseThrow(() -> new ResourceNotFoundException("No log for date"));
        return workLogMapper.toResponse(log);
    }

    private User getUser(Integer userId) {
        if (userId == null) {
            throw new BadRequestException("User id is required");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public WorkLogResponse getById(Integer id) {
        WorkLog log = workLogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("WorkLog not found"));
        return workLogMapper.toResponse(log);
    }

    @Transactional
    public WorkLogResponse update(Integer id, CreateLogRequest request) {
        WorkLog log = workLogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("WorkLog not found"));
        
        log.setWorkDate(request.workDate());
        log.getEntries().clear();
        
        if (request.entries() != null) {
            request.entries().forEach(entry -> {
                WorkEntry workEntry = WorkEntry.builder()
                        .workLog(log)
                        .locationLabel(entry.locationLabel())
                        .latitude(entry.latitude())
                        .longitude(entry.longitude())
                        .projectName(entry.project())
                        .content(entry.content())
                        .startTime(entry.startTime())
                        .endTime(entry.endTime())
                        .progressNote(entry.progressNote())
                        .build();
                log.getEntries().add(workEntry);
            });
        }
        
        return workLogMapper.toResponse(workLogRepository.save(log));
    }

    @Transactional
    public void delete(Integer id) {
        if (!workLogRepository.existsById(id)) {
            throw new EntityNotFoundException("WorkLog not found");
        }
        workLogRepository.deleteById(id);
    }
}
