package com.yidong.manager.repository;

import com.yidong.manager.entity.Task;
import com.yidong.manager.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Integer> {
    List<Task> findByAssigneeIdAndStatusIn(Integer assigneeId, List<TaskStatus> statuses);
    long countByStatusIn(List<TaskStatus> statuses);
    long countByAssigneeIdAndStatusIn(Integer assigneeId, List<TaskStatus> statuses);
    long countByStatus(TaskStatus status);
}
