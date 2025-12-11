package com.yidong.manager.service;

import com.yidong.manager.dto.project.ApproveProjectRequest;
import com.yidong.manager.dto.project.CreateProjectRequest;
import com.yidong.manager.dto.project.ProjectResponse;
import com.yidong.manager.entity.Project;
import com.yidong.manager.entity.User;
import com.yidong.manager.mapper.ProjectMapper;
import com.yidong.manager.repository.ProjectRepository;
import com.yidong.manager.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;

    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll() {
        return projectRepository.findByActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> search(String status, String keyword, Pageable pageable) {
        return projectRepository.search(status, keyword, pageable)
                .map(projectMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> searchForSelection(String keyword) {
        return projectRepository.searchForSelection(keyword)
                .stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Integer id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("项目不存在: " + id));
        return projectMapper.toResponse(project);
    }

    @Transactional
    public ProjectResponse create(CreateProjectRequest request, Integer currentUserId) {
        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("用户不存在: " + currentUserId));

        Project project = projectMapper.toEntity(request);
        project.setProjectCode(generateProjectCode());
        project.setStatus("NOT_STARTED");
        project.setCreatedBy(creator);

        if (request.managerId() != null) {
            User manager = userRepository.findById(request.managerId())
                    .orElseThrow(() -> new EntityNotFoundException("负责人不存在: " + request.managerId()));
            project.setManager(manager);
        }

        Project saved = projectRepository.save(project);
        log.info("项目已创建: {} by user {}", saved.getProjectCode(), currentUserId);
        return projectMapper.toResponse(saved);
    }

    @Transactional
    public ProjectResponse requestProject(CreateProjectRequest request, Integer currentUserId) {
        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("用户不存在: " + currentUserId));

        Project project = projectMapper.toEntity(request);
        project.setProjectCode(generateProjectCode());
        project.setStatus("PENDING_APPROVAL");
        project.setCreatedBy(creator);

        if (request.managerId() != null) {
            User manager = userRepository.findById(request.managerId())
                    .orElseThrow(() -> new EntityNotFoundException("负责人不存在: " + request.managerId()));
            project.setManager(manager);
        }

        Project saved = projectRepository.save(project);
        log.info("项目申请已创建: {} by user {}", saved.getProjectCode(), currentUserId);
        return projectMapper.toResponse(saved);
    }

    @Transactional
    public ProjectResponse update(Integer id, CreateProjectRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("项目不存在: " + id));

        projectMapper.updateEntity(request, project);

        if (request.managerId() != null) {
            User manager = userRepository.findById(request.managerId())
                    .orElseThrow(() -> new EntityNotFoundException("负责人不存在: " + request.managerId()));
            project.setManager(manager);
        }

        Project updated = projectRepository.save(project);
        log.info("项目已更新: {}", updated.getProjectCode());
        return projectMapper.toResponse(updated);
    }

    @Transactional
    public ProjectResponse approve(Integer id, ApproveProjectRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("项目不存在: " + id));

        if (!"PENDING_APPROVAL".equals(project.getStatus())) {
            throw new IllegalStateException("项目状态不是待审批: " + project.getStatus());
        }

        if (request.approved()) {
            project.setStatus("NOT_STARTED");
            log.info("项目已批准: {}", project.getProjectCode());
        } else {
            project.setActive(false);
            log.info("项目已拒绝: {}, 原因: {}", project.getProjectCode(), request.reason());
        }

        Project updated = projectRepository.save(project);
        return projectMapper.toResponse(updated);
    }

    @Transactional
    public void delete(Integer id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("项目不存在: " + id));
        project.setActive(false);
        projectRepository.save(project);
        log.info("项目已删除(软删除): {}", project.getProjectCode());
    }

    @Transactional
    public ProjectResponse updateStatus(Integer id, String newStatus) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("项目不存在: " + id));

        String validStatuses = "NOT_STARTED,IN_PROGRESS,COMPLETED,ARCHIVED";
        if (!validStatuses.contains(newStatus)) {
            throw new IllegalArgumentException("无效的项目状态: " + newStatus);
        }

        project.setStatus(newStatus);
        Project updated = projectRepository.save(project);
        log.info("项目状态已更新: {} -> {}", updated.getProjectCode(), newStatus);
        return projectMapper.toResponse(updated);
    }

    private String generateProjectCode() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "PRJ-" + timestamp;
    }
}
