import { createRouter, createWebHistory } from 'vue-router';
import LoginView from '../views/LoginView.vue';
import ProfileView from '../views/ProfileView.vue';
import AdminLayout from '../components/AdminLayout.vue';
import EmployeeLayout from '../components/EmployeeLayout.vue';
import DashboardOverview from '../views/DashboardOverview.vue';
import { useAuthStore } from '../stores/auth';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', name: 'login', component: LoginView, meta: { public: true } },
    {
      path: '/employee',
      name: 'employee',
      component: EmployeeLayout,
      redirect: '/employee/dashboard',
      meta: { roles: ['EMPLOYEE'] },
      children: [
        {
          path: 'dashboard',
          name: 'employee-dashboard',
          component: () => import('../views/employee/Dashboard.vue'),
          meta: { roles: ['EMPLOYEE'] }
        },
        {
          path: 'logs',
          name: 'employee-logs',
          component: () => import('../views/employee/MyLogs.vue'),
          meta: { roles: ['EMPLOYEE'] }
        },
        {
          path: 'tasks',
          name: 'employee-tasks',
          component: () => import('../views/employee/MyTasks.vue'),
          meta: { roles: ['EMPLOYEE'] }
        },
        {
          path: 'messages',
          name: 'employee-messages',
          component: () => import('../views/employee/Messages.vue'),
          meta: { roles: ['EMPLOYEE'] }
        }
      ]
    },
    {
      path: '/admin',
      name: 'admin',
      component: AdminLayout,
      redirect: '/admin/overview',
      meta: { roles: ['ADMIN'] },
      children: [
        {
          path: 'overview',
          name: 'admin-overview',
          component: DashboardOverview,
          meta: { roles: ['ADMIN'] }
        },
        {
          path: 'employees',
          name: 'admin-employees',
          component: () => import('../views/admin/EmployeeManagement.vue'),
          meta: { roles: ['ADMIN'] }
        },
        {
          path: 'logs',
          name: 'admin-logs',
          component: () => import('../views/admin/LogManagement.vue'),
          meta: { roles: ['ADMIN'] }
        },
        {
          path: 'projects',
          name: 'admin-projects',
          component: () => import('../views/admin/ProjectManagement.vue'),
          meta: { roles: ['ADMIN'] }
        },
        {
          path: 'tasks',
          name: 'admin-tasks',
          component: () => import('../views/admin/TaskManagement.vue'),
          meta: { roles: ['ADMIN'] }
        },
        {
          path: 'notifications',
          name: 'admin-notifications',
          component: () => import('../views/admin/NotificationManagement.vue'),
          meta: { roles: ['ADMIN'] }
        }
      ]
    },
    {
      path: '/profile',
      name: 'profile',
      component: ProfileView,
      meta: { roles: ['ADMIN', 'EMPLOYEE'] }
    }
  ]
});

router.beforeEach(async (to, _from, next) => {
  const auth = useAuthStore();
  if (!auth.profile && auth.isAuthenticated) {
    await auth.bootstrap();
  }
  if (to.meta.public) {
    return auth.isAuthenticated && to.path === '/login'
      ? next(auth.role === 'ADMIN' ? '/admin' : '/employee')
      : next();
  }
  if (!auth.isAuthenticated) {
    return next('/login');
  }
  const allowedRoles = to.meta.roles as string[] | undefined;
  if (allowedRoles && !allowedRoles.includes(auth.role!)) {
    return next(auth.role === 'ADMIN' ? '/admin' : '/employee');
  }
  return next();
});

export default router;
