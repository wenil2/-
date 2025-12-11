package com.yidong.manager.service;

import com.yidong.manager.dto.dashboard.DashboardStatsResponse;
import com.yidong.manager.model.TaskStatus;
import com.yidong.manager.repository.NotificationRepository;
import com.yidong.manager.repository.TaskRepository;
import com.yidong.manager.repository.UserRepository;
import com.yidong.manager.repository.WorkLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final WorkLogRepository workLogRepository;
    private final TaskRepository taskRepository;
    private final NotificationRepository notificationRepository;

    /**
     * 获取管理员仪表板统计数据
     */
    @Transactional(readOnly = true)
    public DashboardStatsResponse getAdminStats() {
        // 员工总数（所有用户）
        long totalEmployees = userRepository.count();

        // 今日打卡数
        LocalDate today = LocalDate.now();
        long todayWorkLogs = workLogRepository.countByWorkDate(today);

        // 待办任务数（OPEN 和 IN_PROGRESS 状态）
        long pendingTasks = taskRepository.countByStatusIn(
            List.of(TaskStatus.OPEN, TaskStatus.IN_PROGRESS)
        );

        // 未读通知数
        long unreadNotifications = notificationRepository.countByReadFlag(false);

        // 最近活动数据
        DashboardStatsResponse.RecentActivity recentActivity = getRecentActivity();

        return new DashboardStatsResponse(
            totalEmployees,
            todayWorkLogs,
            pendingTasks,
            unreadNotifications,
            recentActivity
        );
    }

    /**
     * 获取员工个人仪表板统计数据
     */
    @Transactional(readOnly = true)
    public DashboardStatsResponse getEmployeeStats(Integer userId) {
        // 我的待办任务数
        long pendingTasks = taskRepository.countByAssigneeIdAndStatusIn(
            userId,
            List.of(TaskStatus.OPEN, TaskStatus.IN_PROGRESS)
        );

        // 我的未读通知数
        long unreadNotifications = notificationRepository.countByRecipientIdAndReadFlag(userId, false);

        // 我的今日打卡
        LocalDate today = LocalDate.now();
        long todayWorkLogs = workLogRepository.countByUserIdAndWorkDate(userId, today);

        return new DashboardStatsResponse(
            0,  // 员工不需要看总员工数
            todayWorkLogs,
            pendingTasks,
            unreadNotifications,
            new DashboardStatsResponse.RecentActivity(0, 0, 0)
        );
    }

    private DashboardStatsResponse.RecentActivity getRecentActivity() {
        LocalDate today = LocalDate.now();
        
        // 今日活跃员工数（今天打过卡的员工）
        long activeEmployeesToday = workLogRepository.countByWorkDate(today);

        // 本周完成任务数（简化：所有已完成任务）
        long completedTasksThisWeek = taskRepository.countByStatus(TaskStatus.COMPLETED);

        // 本月新增员工数（简化：返回0，后续可根据用户创建时间统计）
        long newEmployeesThisMonth = 0;

        return new DashboardStatsResponse.RecentActivity(
            activeEmployeesToday,
            completedTasksThisWeek,
            newEmployeesThisMonth
        );
    }
}
