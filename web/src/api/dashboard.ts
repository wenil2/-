import { get } from './request'

export interface DashboardStats {
  totalEmployees: number
  todayWorkLogs: number
  pendingTasks: number
  unreadNotifications: number
  recentActivity: {
    activeEmployeesToday: number
    completedTasksThisWeek: number
    newEmployeesThisMonth: number
  }
}

export const dashboardApi = {
  getAdminStats: () => get<DashboardStats>('/dashboard/admin/stats'),
  getEmployeeStats: () => get<DashboardStats>('/dashboard/employee/stats')
}
