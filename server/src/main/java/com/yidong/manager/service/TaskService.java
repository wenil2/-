package com.yidong.manager.service;

import com.yidong.manager.dto.task.TaskRequest;
import com.yidong.manager.dto.task.TaskResponse;
import com.yidong.manager.dto.task.TaskStatusUpdateRequest;
import com.yidong.manager.entity.Task;
import com.yidong.manager.entity.User;
import com.yidong.manager.exception.BadRequestException;
import com.yidong.manager.exception.ResourceNotFoundException;
import com.yidong.manager.mapper.TaskMapper;
import com.yidong.manager.model.TaskStatus;
import com.yidong.manager.repository.TaskRepository;
import com.yidong.manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import java.time.OffsetDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;
    private final NotificationService notificationService;

    @Transactional
    public TaskResponse createTask(Integer creatorId, TaskRequest request) {
        User creator = fetchUser(creatorId);
        User assignee = fetchUser(request.assigneeId());
        Task task = Task.builder()
                .assignee(assignee)
                .createdBy(creator)
                .title(request.title())
                .description(request.description())
                .dueDate(request.dueDate())
                .priority(request.priority())
                .status(TaskStatus.OPEN)
                .createdAt(OffsetDateTime.now())
                .build();
        Task persisted = taskRepository.save(Objects.requireNonNull(task));
        notificationService.notifyTaskAssignment(assignee, persisted);
        return taskMapper.toResponse(persisted);
    }

    public List<TaskResponse> forEmployee(Integer employeeId) {
        List<Task> tasks = taskRepository.findByAssigneeIdAndStatusIn(employeeId, List.of(TaskStatus.OPEN, TaskStatus.IN_PROGRESS));
        return tasks.stream().map(taskMapper::toResponse).toList();
    }

    @Transactional
    public TaskResponse updateStatus(Integer taskId, TaskStatusUpdateRequest request) {
        if (taskId == null) {
            throw new BadRequestException("Task id is required");
        }
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        task.setStatus(request.status());
        if (request.progressNote() != null && !request.progressNote().isBlank()) {
            String base = task.getDescription() == null ? "" : task.getDescription() + "\n";
            task.setDescription(base + "Progress: " + request.progressNote());
        }
        return taskMapper.toResponse(task);
    }

    private User fetchUser(Integer id) {
        if (id == null) {
            throw new BadRequestException("User id is required");
        }
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
