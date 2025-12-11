package com.yidong.manager.controller;

import com.yidong.manager.dto.task.TaskRequest;
import com.yidong.manager.dto.task.TaskResponse;
import com.yidong.manager.dto.task.TaskStatusUpdateRequest;
import com.yidong.manager.security.UserPrincipal;
import com.yidong.manager.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public TaskResponse assign(@AuthenticationPrincipal UserPrincipal principal,
                               @Valid @RequestBody TaskRequest request) {
        return taskService.createTask(principal.id(), request);
    }

    @GetMapping("/my")
    public List<TaskResponse> myTasks(@AuthenticationPrincipal UserPrincipal principal) {
        return taskService.forEmployee(principal.id());
    }

    @PatchMapping("/{taskId}")
    public TaskResponse updateStatus(@PathVariable Integer taskId,
                                     @Valid @RequestBody TaskStatusUpdateRequest request) {
        return taskService.updateStatus(taskId, request);
    }
}
