package com.yidong.manager.dto.dashboard;

/**
 * 仪表板统计数据响应
 */
public record DashboardStatsResponse(
        long totalEmployees,           // 员工总数
        long todayWorkLogs,            // 今日打卡数
        long pendingTasks,             // 待办任务数
        long unreadNotifications,      // 未读通知数
        RecentActivity recentActivity  // 最近活动数据
) {
    public record RecentActivity(
            long activeEmployeesToday,     // 今日活跃员工数
            long completedTasksThisWeek,   // 本周完成任务数
            long newEmployeesThisMonth     // 本月新增员工数
    ) {}
}
