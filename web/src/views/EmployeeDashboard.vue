<template>
  <div class="min-h-screen bg-primary-50">
    <header class="bg-white shadow-sm">
      <div class="max-w-6xl mx-auto flex items-center justify-between p-6">
        <div>
          <p class="text-sm text-gray-500">{{ today }}</p>
          <h1 class="text-2xl font-semibold text-primary-700">员工工作台</h1>
        </div>
        <div class="flex items-center gap-4">
          <div class="flex items-center gap-3">
            <img
              v-if="avatarUrl"
              :src="avatarUrl"
              alt="avatar"
              class="h-10 w-10 rounded-full object-cover border border-primary-100"
            />
            <div v-else class="h-10 w-10 rounded-full bg-primary-100 text-primary-700 flex items-center justify-center">
              {{ initials }}
            </div>
            <div class="leading-tight">
              <p class="text-gray-700 font-medium">{{ auth.profile?.fullName }}</p>
              <p class="text-xs text-gray-400">{{ roleLabel }}</p>
            </div>
          </div>
          <router-link class="text-sm text-primary-600" to="/profile">个人资料</router-link>
          <button class="text-sm text-primary-600" @click="logout">退出</button>
        </div>
      </div>
    </header>

    <main class="max-w-6xl mx-auto py-8 space-y-8">
      <section class="bg-white rounded-2xl shadow p-6 border border-primary-100">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-lg font-semibold text-primary-700">今日日志</h2>
          <button class="text-sm text-primary-600" @click="addEntry">新增记录</button>
        </div>

        <div class="space-y-6">
          <div v-for="(entry, index) in entries" :key="index" class="border border-primary-100 rounded-xl p-4">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <label class="block">
                <span class="label">工作地点</span>
                <input v-model="entry.locationLabel" class="input" placeholder="上海市徐汇区" />
              </label>
              <div class="flex items-end gap-2">
                <label class="block flex-1">
                  <span class="label">GPS</span>
                  <input v-model.number="entry.latitude" class="input" placeholder="纬度" />
                </label>
                <label class="block flex-1">
                  <span class="sr-only">经度</span>
                  <input v-model.number="entry.longitude" class="input" placeholder="经度" />
                </label>
                <button class="btn-secondary" type="button" @click="captureLocation(index)">定位</button>
              </div>
              <label class="block">
                <span class="label">项目</span>
                <input v-model="entry.project" class="input" placeholder="项目名称" />
              </label>
              <label class="block">
                <span class="label">时间段</span>
                <div class="flex gap-2">
                  <input v-model="entry.startTime" type="time" class="input" />
                  <span class="text-gray-400">-</span>
                  <input v-model="entry.endTime" type="time" class="input" />
                </div>
              </label>
            </div>
            <label class="block mt-4">
              <span class="label">工作内容</span>
              <textarea v-model="entry.content" class="input" rows="3"></textarea>
            </label>
            <label class="block mt-4">
              <span class="label">进度汇报</span>
              <textarea v-model="entry.progressNote" class="input" rows="2"></textarea>
            </label>
          </div>
        </div>
        <div class="mt-6 flex justify-end">
          <button class="btn" :disabled="saving" @click="saveLog">{{ saving ? '保存中...' : '提交日志' }}</button>
        </div>
      </section>

      <section class="bg-white rounded-2xl shadow p-6 border border-primary-100">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-lg font-semibold text-primary-700">我的日志记录</h2>
          <div class="text-sm text-gray-500">共 {{ myLogPage.totalElements || 0 }} 条</div>
        </div>
        <div v-if="myLogsData.length" class="space-y-4 max-h-96 overflow-auto pr-1">
          <article v-for="log in myLogsData" :key="log.id" class="border border-primary-100 rounded-xl p-4">
            <div class="flex justify-between text-sm text-gray-600 mb-2">
              <span>日期：{{ log.workDate }}</span>
              <span>记录数：{{ log.entries.length }}</span>
            </div>
            <ul class="text-sm text-gray-700 space-y-2">
              <li v-for="entry in log.entries" :key="entry.id">
                <p class="font-medium">{{ entry.project }} · {{ entry.locationLabel }}</p>
                <p>时间：{{ entry.startTime }} - {{ entry.endTime }}</p>
                <p>内容：{{ entry.content }}</p>
              </li>
            </ul>
          </article>
        </div>
        <p v-else class="text-sm text-gray-500">暂无历史日志</p>
      </section>

      <section class="grid grid-cols-1 md:grid-cols-2 gap-6">
        <article class="bg-white rounded-2xl shadow p-6 border border-primary-100">
          <h2 class="text-lg font-semibold text-primary-700 mb-4">任务列表</h2>
          <ul class="space-y-4">
            <li v-for="task in tasks" :key="task.id" class="border rounded-xl p-4">
              <div class="flex items-center justify-between">
                <div>
                  <p class="font-semibold text-gray-800">{{ task.title }}</p>
                  <p class="text-sm text-gray-500">截止：{{ task.dueDate || '不限' }}</p>
                </div>
                <span class="text-xs px-2 py-1 rounded-full bg-primary-100 text-primary-700">{{ task.status }}</span>
              </div>
              <p class="text-gray-600 mt-2">{{ task.description }}</p>
            </li>
            <li v-if="!tasks.length" class="text-gray-500 text-sm">暂无任务</li>
          </ul>
        </article>

        <article class="bg-white rounded-2xl shadow p-6 border border-primary-100">
          <h2 class="text-lg font-semibold text-primary-700 mb-4">通知提醒</h2>
          <ul class="space-y-3 max-h-72 overflow-auto">
            <li v-for="notification in notifications" :key="notification.id" class="border rounded-xl p-3">
              <p class="text-sm text-gray-700">{{ notification.payload }}</p>
              <p class="text-xs text-gray-400 mt-1">{{ new Date(notification.createdAt).toLocaleString() }}</p>
            </li>
            <li v-if="!notifications.length" class="text-gray-500 text-sm">暂无通知</li>
          </ul>
        </article>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useAuthStore } from '../stores/auth';
import { upsertLog, myLogs as fetchMyLogs } from '../api/logs';
import { myTasks } from '../api/tasks';
import { fetchNotifications } from '../api/notifications';

const auth = useAuthStore();
const today = new Date().toISOString().slice(0, 10);
interface WorkEntryForm {
  locationLabel: string;
  latitude?: number;
  longitude?: number;
  project: string;
  content: string;
  startTime: string;
  endTime: string;
  progressNote?: string;
}

interface TaskItem {
  id: string;
  title: string;
  description?: string;
  dueDate?: string;
  status: string;
}

interface NotificationItem {
  id: string;
  payload: string;
  createdAt: string;
}

const defaultEntry = (): WorkEntryForm => ({
  locationLabel: '',
  latitude: undefined,
  longitude: undefined,
  project: '',
  content: '',
  startTime: '09:00',
  endTime: '18:00',
  progressNote: ''
});

const entries = ref<WorkEntryForm[]>([defaultEntry()]);
const saving = ref(false);
const tasks = ref<TaskItem[]>([]);
const notifications = ref<NotificationItem[]>([]);
const myLogsData = ref<any[]>([]);
const myLogPage = ref({ totalElements: 0 });
const avatarUrl = computed(() => auth.profile?.avatarUrl);
const initials = computed(() => auth.profile?.fullName?.slice(0, 1) ?? '用户');
const roleLabel = computed(() => (auth.profile?.role === 'ADMIN' ? '系统管理员' : '员工'));

onMounted(async () => {
  try {
    const [taskList, notificationList, logsPage] = await Promise.all([
      myTasks(),
      fetchNotifications(),
      fetchMyLogs({ page: 0, size: 5 })
    ]);
    tasks.value = taskList;
    notifications.value = notificationList;
    myLogsData.value = logsPage.content ?? [];
    myLogPage.value = logsPage;
  } catch (err) {
    console.error('加载任务/通知/日志失败', err);
  }
});

function addEntry() {
  entries.value.push(defaultEntry());
}

function captureLocation(index: number) {
  if (!navigator.geolocation) {
    alert('当前浏览器不支持定位');
    return;
  }
  navigator.geolocation.getCurrentPosition((pos) => {
    entries.value[index].latitude = Number(pos.coords.latitude.toFixed(6));
    entries.value[index].longitude = Number(pos.coords.longitude.toFixed(6));
  });
}

async function saveLog() {
  saving.value = true;
  try {
    await upsertLog({
      workDate: today,
      entries: entries.value.map((entry) => ({
        locationLabel: entry.locationLabel,
        latitude: entry.latitude,
        longitude: entry.longitude,
        project: entry.project,
        content: entry.content,
        startTime: entry.startTime,
        endTime: entry.endTime,
        progressNote: entry.progressNote
      }))
    });
    alert('日志已提交');
  } finally {
    saving.value = false;
  }
}

function logout() {
  auth.logout();
  window.location.href = '/login';
}
</script>

<style scoped>
.label {
  @apply text-sm text-gray-500;
}
.input {
  @apply mt-1 w-full border border-primary-100 rounded-lg px-4 py-2 focus:outline-none focus:ring-2 focus:ring-primary-400 bg-white;
}
.btn {
  @apply bg-primary-600 text-white px-6 py-2 rounded-lg font-semibold hover:bg-primary-700 transition shadow;
}
.btn-secondary {
  @apply border border-primary-200 text-primary-600 px-4 py-2 rounded-lg hover:bg-primary-50;
}
</style>
