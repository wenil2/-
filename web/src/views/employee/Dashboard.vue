<template>
  <div class="space-y-6">
    <!-- 快速操作卡片 -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6 hover:shadow-md transition-shadow">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-lg font-semibold text-gray-800">今日日志</h3>
          <div class="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
            <svg class="w-6 h-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
          </div>
        </div>
        <p class="text-3xl font-bold text-gray-900 mb-2">{{ todayLogCount }}</p>
        <p class="text-sm text-gray-500 mb-4">{{ todayLogCount > 0 ? '已填写' : '未填写' }}</p>
        <router-link to="/employee/logs" class="text-sm text-primary-600 hover:text-primary-700 font-medium">
          查看详情 →
        </router-link>
      </div>

      <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6 hover:shadow-md transition-shadow">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-lg font-semibold text-gray-800">待办任务</h3>
          <div class="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
            <svg class="w-6 h-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
            </svg>
          </div>
        </div>
        <p class="text-3xl font-bold text-gray-900 mb-2">{{ pendingTaskCount }}</p>
        <p class="text-sm text-gray-500 mb-4">个任务待处理</p>
        <router-link to="/employee/tasks" class="text-sm text-primary-600 hover:text-primary-700 font-medium">
          查看任务 →
        </router-link>
      </div>

      <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6 hover:shadow-md transition-shadow">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-lg font-semibold text-gray-800">未读消息</h3>
          <div class="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center">
            <svg class="w-6 h-6 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
            </svg>
          </div>
        </div>
        <p class="text-3xl font-bold text-gray-900 mb-2">{{ unreadMessageCount }}</p>
        <p class="text-sm text-gray-500 mb-4">条未读</p>
        <router-link to="/employee/messages" class="text-sm text-primary-600 hover:text-primary-700 font-medium">
          查看消息 →
        </router-link>
      </div>
    </div>

    <!-- 快速填写日志 -->
    <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-xl font-semibold text-gray-800">快速填写日志</h2>
        <span class="text-sm text-gray-500">{{ currentDate }}</span>
      </div>

      <form @submit.prevent="submitLog" class="space-y-4">
        <div v-for="(entry, index) in entries" :key="index" class="border border-gray-200 rounded-lg p-4 space-y-4">
          <div class="flex items-center justify-between mb-2">
            <h3 class="font-medium text-gray-700">工作条目 {{ index + 1 }}</h3>
            <button
              v-if="entries.length > 1"
              type="button"
              @click="removeEntry(index)"
              class="text-sm text-red-600 hover:text-red-700"
            >
              删除
            </button>
          </div>

          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <LocationSelector
              v-model="entry.locationLabel"
              label="工作地点"
              required
            />

            <ProjectSelector
              v-model="entry.project"
              label="项目名称"
              :allow-create="true"
              required
            />
          </div>

          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">开始时间</label>
              <input
                v-model="entry.startTime"
                type="time"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                required
              />
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">结束时间</label>
              <input
                v-model="entry.endTime"
                type="time"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                required
              />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">工作内容</label>
            <textarea
              v-model="entry.content"
              rows="3"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
              placeholder="详细描述今日工作内容..."
              required
            ></textarea>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">进度汇报</label>
            <textarea
              v-model="entry.progressNote"
              rows="2"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
              placeholder="项目进度、遇到的问题等..."
            ></textarea>
          </div>
        </div>

        <div class="flex items-center justify-between pt-4">
          <button
            type="button"
            @click="addEntry"
            class="px-4 py-2 text-primary-600 hover:text-primary-700 font-medium"
          >
            + 添加工作条目
          </button>

          <button
            type="submit"
            :disabled="saving"
            class="px-6 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 disabled:opacity-50 disabled:cursor-not-allowed font-medium"
          >
            {{ saving ? '提交中...' : '提交日志' }}
          </button>
        </div>
      </form>
    </div>

    <!-- 最近日志 -->
    <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
      <h2 class="text-xl font-semibold text-gray-800 mb-4">最近日志</h2>
      <div v-if="loading" class="text-center py-8 text-gray-500">加载中...</div>
      <div v-else-if="recentLogs.length === 0" class="text-center py-8 text-gray-500">暂无日志记录</div>
      <div v-else class="space-y-4">
        <div
          v-for="log in recentLogs"
          :key="log.id"
          class="border border-gray-200 rounded-lg p-4 hover:border-primary-300 transition-colors"
        >
          <div class="flex items-center justify-between mb-3">
            <span class="text-sm font-medium text-gray-700">{{ log.workDate }}</span>
            <span class="text-xs text-gray-500">{{ log.entries.length }} 个条目</span>
          </div>
          <div class="space-y-2">
            <div v-for="entry in log.entries.slice(0, 2)" :key="entry.id" class="text-sm text-gray-600">
              <p class="font-medium">{{ entry.project }} · {{ entry.locationLabel }}</p>
              <p class="text-xs text-gray-500">{{ entry.startTime }} - {{ entry.endTime }}</p>
            </div>
            <router-link
              :to="`/employee/logs?date=${log.workDate}`"
              class="inline-block text-sm text-primary-600 hover:text-primary-700 mt-2"
            >
              查看详情 →
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useAuthStore } from '@/stores/auth';
import { post, get } from '@/api/request';
import LocationSelector from '@/components/LocationSelector.vue';
import ProjectSelector from '@/components/ProjectSelector.vue';

const auth = useAuthStore();

const todayLogCount = ref(0);
const pendingTaskCount = ref(0);
const unreadMessageCount = ref(0);
const recentLogs = ref<any[]>([]);
const loading = ref(false);
const saving = ref(false);

interface WorkEntry {
  locationLabel: string;
  latitude?: number;
  longitude?: number;
  project: string;
  content: string;
  startTime: string;
  endTime: string;
  progressNote: string;
}

const entries = ref<WorkEntry[]>([
  {
    locationLabel: '',
    project: '',
    content: '',
    startTime: '09:00',
    endTime: '18:00',
    progressNote: ''
  }
]);

const currentDate = computed(() => {
  return new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' });
});

const addEntry = () => {
  entries.value.push({
    locationLabel: '',
    project: '',
    content: '',
    startTime: '09:00',
    endTime: '18:00',
    progressNote: ''
  });
};

const removeEntry = (index: number) => {
  entries.value.splice(index, 1);
};

const submitLog = async () => {
  try {
    saving.value = true;
    const today = new Date().toISOString().split('T')[0];
    await post('/logs', {
      workDate: today,
      entries: entries.value
    });
    alert('日志提交成功!');
    // 重置表单
    entries.value = [{
      locationLabel: '',
      project: '',
      content: '',
      startTime: '09:00',
      endTime: '18:00',
      progressNote: ''
    }];
    loadStats();
    loadRecentLogs();
  } catch (error: any) {
    alert('提交失败: ' + (error.response?.data?.message || '网络错误'));
  } finally {
    saving.value = false;
  }
};

const loadStats = async () => {
  try {
    const today = new Date().toISOString().split('T')[0];
    const response = await get(`/logs/daily?date=${today}`);
    todayLogCount.value = response.entries?.length || 0;
  } catch {
    todayLogCount.value = 0;
  }
  // TODO: 加载任务和消息统计
  pendingTaskCount.value = 0;
  unreadMessageCount.value = 0;
};

const loadRecentLogs = async () => {
  try {
    loading.value = true;
    const response = await get('/logs/mine?page=0&size=5');
    recentLogs.value = response.content || [];
  } catch (error) {
    console.error('加载最近日志失败:', error);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadStats();
  loadRecentLogs();
});
</script>
