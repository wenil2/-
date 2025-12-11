package com.yidong.manager.controller;

import com.yidong.manager.dto.dashboard.DashboardStatsResponse;
import com.yidong.manager.security.UserPrincipal;
import com.yidong.manager.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 获取管理员仪表板统计数据
     */
    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public DashboardStatsResponse getAdminStats() {
        return dashboardService.getAdminStats();
    }

    /**
     * 获取员工个人仪表板统计数据
     */
    @GetMapping("/employee/stats")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public DashboardStatsResponse getEmployeeStats(@AuthenticationPrincipal UserPrincipal principal) {
        return dashboardService.getEmployeeStats(principal.id());
    }
}
