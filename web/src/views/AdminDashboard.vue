<template>
  <div class="min-h-screen bg-primary-50">
    <header class="bg-white shadow-sm">
      <div class="max-w-6xl mx-auto flex items-center justify-between p-6">
        <div>
          <p class="text-sm text-gray-500">管理员</p>
          <h1 class="text-2xl font-semibold text-primary-700">日志总览</h1>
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
            <div class="text-right leading-tight">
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
          <div>
            <h2 class="text-lg font-semibold text-primary-700">注册新员工</h2>
            <p class="text-sm text-gray-500">创建账号后员工即可使用客户端登录并提交日志</p>
          </div>
          <span class="text-xs px-2 py-1 bg-primary-100 text-primary-700 rounded-full">角色：EMPLOYEE</span>
        </div>
        <form class="grid grid-cols-1 md:grid-cols-2 gap-4" @submit.prevent="handleRegister">
          <label class="block">
            <span class="label">用户名</span>
            <input v-model="registerForm.username" class="input" required placeholder="登录用户名" />
          </label>
          <label class="block">
            <span class="label">初始密码</span>
            <input v-model="registerForm.password" type="password" class="input" required placeholder="至少6位" />
          </label>
          <label class="block">
            <span class="label">姓名</span>
            <input v-model="registerForm.fullName" class="input" required />
          </label>
          <label class="block">
            <span class="label">手机号</span>
            <input v-model="registerForm.phone" class="input" required />
          </label>
          <div class="md:col-span-2 flex items-center justify-between">
            <p class="text-sm text-gray-500">角色固定为员工，如需管理员账号请联系系统维护人员。</p>
            <button class="btn" type="submit" :disabled="registering">{{ registering ? '创建中' : '创建账号' }}</button>
          </div>
        </form>
      </section>

      <section class="bg-white rounded-2xl shadow p-6 border border-primary-100">
        <div class="flex flex-col md:flex-row md:items-end md:justify-between gap-4 mb-4">
          <div>
            <h2 class="text-lg font-semibold text-primary-700">员工列表</h2>
            <p class="text-sm text-gray-500">管理员可快速查看员工信息并用于指派任务</p>
          </div>
          <form class="flex flex-col md:flex-row gap-3" @submit.prevent="loadEmployees">
            <input v-model="employeeFilters.keyword" class="input" placeholder="姓名/账号/手机号" />
            <select v-model="employeeFilters.role" class="input">
              <option value="">全部角色</option>
              <option value="EMPLOYEE">员工</option>
              <option value="ADMIN">管理员</option>
            </select>
            <button class="btn" type="submit" :disabled="loadingEmployees">{{ loadingEmployees ? '查询中' : '查询' }}</button>
          </form>
        </div>

        <div class="overflow-x-auto border border-primary-100 rounded-xl">
          <table class="min-w-full text-sm">
            <thead class="bg-primary-50 text-primary-700">
              <tr>
                <th class="px-4 py-2 text-left">姓名</th>
                <th class="px-4 py-2 text-left">用户名</th>
                <th class="px-4 py-2 text-left">手机号</th>
                <th class="px-4 py-2 text-left">角色</th>
                <th class="px-4 py-2 text-left">状态</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in employees" :key="user.id" class="border-t border-primary-100">
                <td class="px-4 py-2">{{ user.fullName }}</td>
                <td class="px-4 py-2 text-gray-600">{{ user.username }}</td>
                <td class="px-4 py-2 text-gray-600">{{ user.phone }}</td>
                <td class="px-4 py-2 text-gray-600">{{ user.role === 'ADMIN' ? '管理员' : '员工' }}</td>
                <td class="px-4 py-2">
                  <span
                    class="px-2 py-1 text-xs rounded-full"
                    :class="user.enabled ? 'bg-green-100 text-green-700' : 'bg-gray-200 text-gray-600'"
                  >
                    {{ user.enabled ? '启用' : '禁用' }}
                  </span>
                </td>
              </tr>
              <tr v-if="!employees.length && !loadingEmployees">
                <td colspan="5" class="px-4 py-6 text-center text-gray-500">暂无数据</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section class="bg-white rounded-2xl shadow p-6 border border-primary-100">
        <h2 class="text-lg font-semibold text-primary-700 mb-4">搜索日志</h2>
        <form class="grid grid-cols-1 md:grid-cols-3 gap-4" @submit.prevent="fetchLogs">
          <label class="block">
            <span class="label">员工ID</span>
            <input v-model="filters.employeeId" class="input" placeholder="UUID" />
          </label>
          <label class="block">
            <span class="label">手机号</span>
            <input v-model="filters.phone" class="input" placeholder="手机号" />
          </label>
          <label class="block">
            <span class="label">地点关键字</span>
            <input v-model="filters.locationKeyword" class="input" placeholder="园区/地址" />
          </label>
          <label class="block">
            <span class="label">开始日期</span>
            <input v-model="filters.dateFrom" type="date" class="input" />
          </label>
          <label class="block">
            <span class="label">结束日期</span>
            <input v-model="filters.dateTo" type="date" class="input" />
          </label>
          <div class="flex items-end">
            <button class="btn" type="submit" :disabled="loadingLogs">{{ loadingLogs ? '搜索中' : '搜索' }}</button>
          </div>
        </form>

        <div class="mt-6">
          <h3 class="text-md font-semibold text-gray-700 mb-3">搜索结果</h3>
          <div v-if="logs.content.length" class="space-y-4 max-h-96 overflow-auto pr-2">
            <article v-for="log in logs.content" :key="log.id" class="border border-primary-100 rounded-xl p-4">
              <div class="flex justify-between">
                <div>
                  <p class="font-semibold text-gray-800">{{ log.employee.fullName }}</p>
                  <p class="text-sm text-gray-500">{{ log.workDate }}</p>
                </div>
                <span class="text-xs px-2 py-1 bg-primary-100 text-primary-700 rounded-full">{{ log.summaryStatus }}</span>
              </div>
              <ul class="mt-3 space-y-2">
                <li v-for="entry in log.entries" :key="entry.id" class="text-sm text-gray-600">
                  <p>地点：{{ entry.locationLabel }} · 项目：{{ entry.project }}</p>
                  <p>时间：{{ entry.startTime }} - {{ entry.endTime }}</p>
                  <p>内容：{{ entry.content }}</p>
                </li>
              </ul>
            </article>
          </div>
          <p v-else class="text-sm text-gray-500">暂无记录</p>
        </div>
      </section>

      <section class="grid grid-cols-1 md:grid-cols-2 gap-6">
        <article class="bg-white rounded-2xl shadow p-6 border border-primary-100">
          <h2 class="text-lg font-semibold text-primary-700 mb-4">分配任务</h2>
          <form class="space-y-4" @submit.prevent="handleAssignTask">
            <label class="block">
              <span class="label">员工</span>
              <select v-model="taskForm.assigneeId" class="input" required>
                <option value="" disabled>请选择员工</option>
                <option v-for="user in employees" :key="user.id" :value="user.id">
                  {{ user.fullName }}（{{ user.username }}）
                </option>
              </select>
            </label>
            <label class="block">
              <span class="label">任务标题</span>
              <input v-model="taskForm.title" class="input" required />
            </label>
            <label class="block">
              <span class="label">任务描述</span>
              <textarea v-model="taskForm.description" class="input" rows="3"></textarea>
            </label>
            <label class="block">
              <span class="label">截止日期</span>
              <input v-model="taskForm.dueDate" type="date" class="input" />
            </label>
            <label class="block">
              <span class="label">优先级</span>
              <select v-model="taskForm.priority" class="input">
                <option value="正常">正常</option>
                <option value="紧急">紧急</option>
              </select>
            </label>
            <button class="btn" type="submit" :disabled="assigning">{{ assigning ? '提交中' : '分配任务' }}</button>
          </form>
        </article>

        <article class="bg-white rounded-2xl shadow p-6 border border-primary-100">
          <h2 class="text-lg font-semibold text-primary-700 mb-4">催报提醒</h2>
          <form class="space-y-4" @submit.prevent="handleRemind">
            <label class="block">
              <span class="label">员工ID列表（用逗号分隔）</span>
              <textarea v-model="remindForm.employeeIds" class="input" rows="3" placeholder="id1,id2" required></textarea>
            </label>
            <label class="block">
              <span class="label">提醒内容</span>
              <textarea v-model="remindForm.message" class="input" rows="3" placeholder="请尽快提交今日工作日志"></textarea>
            </label>
            <div class="flex flex-wrap gap-2 text-sm">
              <button
                v-for="tpl in reminderTemplates"
                :key="tpl"
                type="button"
                class="px-3 py-1 border border-primary-100 rounded-full text-primary-600 hover:bg-primary-50"
                @click="remindForm.message = tpl"
              >
                {{ tpl }}
              </button>
            </div>
            <button class="btn" type="submit" :disabled="reminding">{{ reminding ? '发送中' : '发送提醒' }}</button>
          </form>
        </article>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { useAuthStore } from '../stores/auth';
import { searchLogs } from '../api/logs';
import { assignTask } from '../api/tasks';
import { remindEmployees } from '../api/notifications';
import { registerUser, type RegisterUserPayload } from '../api/auth';
import { fetchUsers, type UserSummary } from '../api/users';

const auth = useAuthStore();
const filters = reactive({
  employeeId: '',
  phone: '',
  locationKeyword: '',
  dateFrom: '',
  dateTo: ''
});

const logs = reactive({ content: [] as any[] });
const loadingLogs = ref(false);
const taskForm = reactive({ assigneeId: '', title: '', description: '', dueDate: '', priority: '正常' });
const assigning = ref(false);
const reminderTemplates = ['请尽快提交今日工作日志', '请补充昨日缺失的工作内容', '请在 17:00 前完成日志提交'];
const remindForm = reactive({ employeeIds: '', message: reminderTemplates[0] });
const reminding = ref(false);
const registerForm = reactive<RegisterUserPayload>({
  username: '',
  password: '',
  fullName: '',
  phone: '',
  role: 'EMPLOYEE'
});
const registering = ref(false);
const employees = ref<UserSummary[]>([]);
const loadingEmployees = ref(false);
const employeeFilters = reactive({ keyword: '', role: '' });
const avatarUrl = computed(() => auth.profile?.avatarUrl);
const initials = computed(() => auth.profile?.fullName?.slice(0, 1) ?? '用户');
const roleLabel = computed(() => (auth.profile?.role === 'ADMIN' ? '系统管理员' : '员工'));

async function fetchLogs() {
  loadingLogs.value = true;
  try {
    const payload = {
      ...filters,
      employeeId: filters.employeeId || undefined,
      phone: filters.phone || undefined,
      locationKeyword: filters.locationKeyword || undefined,
      dateFrom: filters.dateFrom || undefined,
      dateTo: filters.dateTo || undefined,
      page: 0,
      size: 20
    };
    const response = await searchLogs(payload);
    logs.content = response.content ?? [];
  } finally {
    loadingLogs.value = false;
  }
}

async function handleAssignTask() {
  assigning.value = true;
  try {
    await assignTask(taskForm);
    alert('任务已分配');
    Object.assign(taskForm, { assigneeId: '', title: '', description: '', dueDate: '', priority: '正常' });
  } finally {
    assigning.value = false;
  }
}

async function handleRemind() {
  reminding.value = true;
  try {
    const ids = remindForm.employeeIds.split(',').map((id) => id.trim()).filter(Boolean);
    await remindEmployees(ids, remindForm.message);
    alert('提醒已发送');
    remindForm.employeeIds = '';
    remindForm.message = '';
  } finally {
    reminding.value = false;
  }
}

async function handleRegister() {
  if (!registerForm.username || !registerForm.password) {
    return;
  }
  registering.value = true;
  try {
    await registerUser({ ...registerForm });
    alert('员工账号已创建');
    Object.assign(registerForm, { username: '', password: '', fullName: '', phone: '', role: 'EMPLOYEE' as const });
  } catch (error: any) {
    const message = error?.response?.data?.message ?? '创建失败，请稍后再试';
    alert(message);
  } finally {
    registering.value = false;
  }
}

function logout() {
  auth.logout();
  window.location.href = '/login';
}

onMounted(() => {
  fetchLogs();
  loadEmployees();
});

async function loadEmployees() {
  loadingEmployees.value = true;
  try {
    const response = await fetchUsers({
      keyword: employeeFilters.keyword || undefined,
      role: employeeFilters.role ? (employeeFilters.role as 'EMPLOYEE' | 'ADMIN') : undefined,
      size: 100,
      page: 0
    });
    employees.value = response.content ?? [];
  } finally {
    loadingEmployees.value = false;
  }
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
  @apply bg-primary-600 text-white px-4 py-2 rounded-lg font-semibold hover:bg-primary-700 transition;
}
</style>
