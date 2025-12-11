<template>
  <div class="min-h-screen bg-gray-100 flex">
    <!-- 侧边栏 -->
    <aside class="w-64 bg-white shadow-lg fixed h-full overflow-y-auto">
      <!-- Logo 区域 -->
      <div class="p-6 border-b">
        <h1 class="text-2xl font-bold text-blue-600">移动管理系统</h1>
        <p class="text-sm text-gray-500 mt-1">管理员控制台</p>
      </div>

      <!-- 导航菜单 -->
      <nav class="p-4">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="flex items-center px-4 py-3 mb-2 rounded-lg transition-colors"
          :class="isActive(item.path) ? 'bg-blue-50 text-blue-600' : 'text-gray-700 hover:bg-gray-50'"
        >
          <component :is="item.icon" class="w-5 h-5 mr-3" />
          <span class="font-medium">{{ item.label }}</span>
          <span v-if="item.badge" class="ml-auto bg-red-500 text-white text-xs px-2 py-1 rounded-full">
            {{ item.badge }}
          </span>
        </router-link>
      </nav>

      <!-- 底部用户区域 -->
      <div class="absolute bottom-0 w-64 p-4 border-t bg-white">
        <div class="flex items-center">
          <div class="w-10 h-10 rounded-full bg-blue-100 flex items-center justify-center">
            <span class="text-blue-600 font-semibold">{{ userInitials }}</span>
          </div>
          <div class="ml-3 flex-1">
            <p class="text-sm font-medium text-gray-700">{{ profile?.fullName }}</p>
            <p class="text-xs text-gray-500">{{ profile?.role }}</p>
          </div>
          <button @click="logout" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"/>
            </svg>
          </button>
        </div>
      </div>
    </aside>

    <!-- 主内容区域 -->
    <main class="flex-1 ml-64">
      <!-- 顶部栏 -->
      <header class="bg-white shadow-sm px-6 py-4">
        <div class="flex items-center justify-between">
          <div>
            <h2 class="text-2xl font-semibold text-gray-800">{{ currentPageTitle }}</h2>
            <p class="text-sm text-gray-500 mt-1">{{ currentPageDescription }}</p>
          </div>
          <div class="flex items-center space-x-4">
            <!-- 通知铃铛 -->
            <button class="relative p-2 text-gray-400 hover:text-gray-600">
              <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"/>
              </svg>
              <span v-if="notificationCount > 0" class="absolute top-0 right-0 bg-red-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
                {{ notificationCount }}
              </span>
            </button>
            <!-- 个人资料 -->
            <router-link to="/profile" class="flex items-center space-x-2">
              <img v-if="profile?.avatarUrl" :src="profile.avatarUrl" class="w-10 h-10 rounded-full" />
              <div v-else class="w-10 h-10 rounded-full bg-blue-100 flex items-center justify-center">
                <span class="text-blue-600 font-semibold">{{ userInitials }}</span>
              </div>
            </router-link>
          </div>
        </div>
      </header>

      <!-- 页面内容 -->
      <div class="p-6">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, h } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const profile = computed(() => authStore.profile)
const notificationCount = computed(() => 0) // TODO: 从 store 获取

const userInitials = computed(() => {
  if (!profile.value?.fullName) return 'A'
  return profile.value.fullName.charAt(0).toUpperCase()
})

// 菜单项
const menuItems = [
  {
    path: '/admin/overview',
    label: '仪表板',
    icon: h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6' })
    ])
  },
  {
    path: '/admin/employees',
    label: '员工管理',
    icon: h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z' })
    ])
  },
  {
    path: '/admin/logs',
    label: '日志管理',
    icon: h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z' })
    ])
  },
  {
    path: '/admin/projects',
    label: '项目管理',
    icon: h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z' })
    ])
  },
  {
    path: '/admin/tasks',
    label: '任务管理',
    icon: h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4' })
    ])
  },
  {
    path: '/admin/notifications',
    label: '消息通知',
    icon: h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9' })
    ]),
    badge: notificationCount.value > 0 ? notificationCount.value : undefined
  }
]

const currentPageTitle = computed(() => {
  const item = menuItems.find(m => route.path.startsWith(m.path))
  return item?.label || '仪表板'
})

const currentPageDescription = computed(() => {
  const descriptions: Record<string, string> = {
    '/admin/overview': '查看系统概览和统计数据',
    '/admin/employees': '管理员工信息和权限',
    '/admin/projects': '管理项目和审核申请',
    '/admin/logs': '查看和管理工作日志',
    '/admin/tasks': '分配和跟踪任务进度',
    '/admin/notifications': '发送和管理系统通知'
  }
  const key = Object.keys(descriptions).find(k => route.path.startsWith(k))
  return key ? descriptions[key] : ''
})

const isActive = (path: string) => {
  return route.path.startsWith(path)
}

const logout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
aside {
  z-index: 10;
}
</style>
