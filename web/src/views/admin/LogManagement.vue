<template>
  <div class="log-management">
    <!-- 筛选栏 -->
    <div class="bg-white rounded-lg shadow-md p-6 mb-6">
      <div class="flex flex-wrap gap-4 items-end">
        <div class="w-48">
          <label class="block text-sm font-medium text-gray-700 mb-2">开始日期</label>
          <input
            v-model="searchForm.dateFrom"
            type="date"
            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
          />
        </div>
        
        <div class="w-48">
          <label class="block text-sm font-medium text-gray-700 mb-2">结束日期</label>
          <input
            v-model="searchForm.dateTo"
            type="date"
            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
          />
        </div>
        
        <div class="flex-1 min-w-[200px]">
          <label class="block text-sm font-medium text-gray-700 mb-2">员工筛选</label>
          <select
            v-model="searchForm.userId"
            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
          >
            <option :value="undefined">全部员工</option>
            <option v-for="user in users" :key="user.id" :value="user.id">
              {{ user.fullName }} ({{ user.username }})
            </option>
          </select>
        </div>
        
        <button
          @click="loadLogs"
          class="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
        >
          查询
        </button>
        
        <button
          @click="openCreateDialog"
          class="px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition"
        >
          + 添加日志
        </button>
      </div>
    </div>

    <!-- 日志列表 -->
    <div class="bg-white rounded-lg shadow-md overflow-hidden">
      <table class="min-w-full divide-y divide-gray-200">
        <thead class="bg-gray-50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">日期</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">员工</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">工作条目数</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-200">
          <tr v-if="loading" class="text-center">
            <td colspan="6" class="px-6 py-8 text-gray-500">加载中...</td>
          </tr>
          <tr v-else-if="logs.length === 0" class="text-center">
            <td colspan="6" class="px-6 py-8 text-gray-500">暂无数据</td>
          </tr>
          <tr v-else v-for="log in logs" :key="log.id" class="hover:bg-gray-50">
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ log.id }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ log.workDate }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ log.userFullName }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ log.entries?.length || 0 }} 条</td>
            <td class="px-6 py-4 whitespace-nowrap">
              <span
                :class="getStatusClass(log.summaryStatus)"
                class="px-2 py-1 text-xs font-semibold rounded-full"
              >
                {{ log.summaryStatus || '未知' }}
              </span>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm space-x-2">
              <button
                @click="openDetailDialog(log)"
                class="text-blue-600 hover:text-blue-800 font-medium"
              >
                详情
              </button>
              <button
                @click="openEditDialog(log)"
                class="text-green-600 hover:text-green-800 font-medium"
              >
                编辑
              </button>
              <button
                @click="confirmDelete(log)"
                class="text-red-600 hover:text-red-800 font-medium"
              >
                删除
              </button>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 分页 -->
      <div v-if="totalPages > 0" class="px-6 py-4 border-t border-gray-200 flex items-center justify-between">
        <div class="text-sm text-gray-700">
          共 {{ totalElements }} 条记录，第 {{ currentPage + 1 }} / {{ totalPages }} 页
        </div>
        <div class="flex gap-2">
          <button
            :disabled="currentPage === 0"
            @click="goToPage(currentPage - 1)"
            class="px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            上一页
          </button>
          <button
            :disabled="currentPage >= totalPages - 1"
            @click="goToPage(currentPage + 1)"
            class="px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            下一页
          </button>
        </div>
      </div>
    </div>

    <!-- 详情对话框 -->
    <div v-if="showDetailDialog && selectedLog" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 overflow-y-auto">
      <div class="bg-white rounded-lg shadow-xl w-full max-w-3xl p-6 m-4">
        <h3 class="text-lg font-semibold text-gray-800 mb-4">工作日志详情</h3>
        
        <div class="space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <div>
              <span class="text-sm text-gray-600">日期：</span>
              <span class="text-sm font-medium">{{ selectedLog.workDate }}</span>
            </div>
            <div>
              <span class="text-sm text-gray-600">员工：</span>
              <span class="text-sm font-medium">{{ selectedLog.userFullName }}</span>
            </div>
            <div>
              <span class="text-sm text-gray-600">状态：</span>
              <span :class="getStatusClass(selectedLog.summaryStatus)" class="px-2 py-1 text-xs font-semibold rounded-full">
                {{ selectedLog.summaryStatus || '未知' }}
              </span>
            </div>
          </div>
          
          <div class="border-t pt-4">
            <h4 class="text-md font-semibold mb-3">工作条目 ({{ selectedLog.entries?.length || 0 }})</h4>
            <div v-if="!selectedLog.entries || selectedLog.entries.length === 0" class="text-gray-500 text-center py-4">
              暂无工作条目
            </div>
            <div v-else class="space-y-3">
              <div v-for="(entry, index) in selectedLog.entries" :key="index" class="border rounded-lg p-4 bg-gray-50">
                <div class="grid grid-cols-2 gap-2 text-sm">
                  <div v-if="entry.projectName">
                    <span class="text-gray-600">项目：</span>
                    <span class="font-medium">{{ entry.projectName }}</span>
                  </div>
                  <div v-if="entry.locationLabel">
                    <span class="text-gray-600">地点：</span>
                    <span class="font-medium">{{ entry.locationLabel }}</span>
                  </div>
                  <div v-if="entry.startTime">
                    <span class="text-gray-600">开始时间：</span>
                    <span class="font-medium">{{ entry.startTime }}</span>
                  </div>
                  <div v-if="entry.endTime">
                    <span class="text-gray-600">结束时间：</span>
                    <span class="font-medium">{{ entry.endTime }}</span>
                  </div>
                </div>
                <div v-if="entry.content" class="mt-2">
                  <span class="text-gray-600 text-sm">工作内容：</span>
                  <p class="text-sm mt-1">{{ entry.content }}</p>
                </div>
                <div v-if="entry.progressNote" class="mt-2">
                  <span class="text-gray-600 text-sm">进度说明：</span>
                  <p class="text-sm mt-1">{{ entry.progressNote }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="flex justify-end mt-6">
          <button
            @click="closeDetailDialog"
            class="px-6 py-2 border border-gray-300 rounded-lg hover:bg-gray-50"
          >
            关闭
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { get, post, put, del } from '@/api/request';

interface WorkEntry {
  id?: number;
  projectName?: string;
  locationLabel?: string;
  content?: string;
  startTime?: string;
  endTime?: string;
  progressNote?: string;
  latitude?: number;
  longitude?: number;
}

interface WorkLog {
  id: number;
  workDate: string;
  userFullName: string;
  summaryStatus?: string;
  entries?: WorkEntry[];
}

interface User {
  id: number;
  username: string;
  fullName: string;
}

interface PageResponse {
  content: WorkLog[];
  totalElements: number;
  totalPages: number;
  number: number;
}

const loading = ref(false);
const logs = ref<WorkLog[]>([]);
const users = ref<User[]>([]);
const currentPage = ref(0);
const totalPages = ref(0);
const totalElements = ref(0);

const searchForm = reactive({
  dateFrom: '',
  dateTo: '',
  userId: undefined as number | undefined,
});

const showDetailDialog = ref(false);
const selectedLog = ref<WorkLog | null>(null);

const loadUsers = async () => {
  try {
    const response: PageResponse = await get('/users?size=100');
    users.value = response.content;
  } catch (error) {
    console.error('加载员工列表失败:', error);
  }
};

const loadLogs = async (page = 0) => {
  try {
    loading.value = true;
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', '10');
    
    if (searchForm.dateFrom) {
      params.append('dateFrom', searchForm.dateFrom);
    }
    if (searchForm.dateTo) {
      params.append('dateTo', searchForm.dateTo);
    }
    if (searchForm.userId) {
      params.append('employeeId', searchForm.userId.toString());
    }
    
    const response: PageResponse = await get(`/logs?${params.toString()}`);
    logs.value = response.content;
    currentPage.value = response.number;
    totalPages.value = response.totalPages;
    totalElements.value = response.totalElements;
  } catch (error) {
    console.error('加载日志列表失败:', error);
    alert('加载日志列表失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

const goToPage = (page: number) => {
  if (page >= 0 && page < totalPages.value) {
    loadLogs(page);
  }
};

const openDetailDialog = async (log: WorkLog) => {
  try {
    const detail: WorkLog = await get(`/logs/${log.id}`);
    selectedLog.value = detail;
    showDetailDialog.value = true;
  } catch (error) {
    console.error('加载日志详情失败:', error);
    alert('加载日志详情失败');
  }
};

const closeDetailDialog = () => {
  showDetailDialog.value = false;
  selectedLog.value = null;
};

const openCreateDialog = () => {
  alert('添加日志功能待实现');
};

const openEditDialog = (log: WorkLog) => {
  alert('编辑日志功能待实现');
};

const confirmDelete = async (log: WorkLog) => {
  if (!confirm(`确定要删除 ${log.workDate} 的工作日志吗？此操作不可撤销。`)) {
    return;
  }
  
  try {
    await del(`/logs/${log.id}`);
    alert('日志删除成功');
    
    if (logs.value.length === 1 && currentPage.value > 0) {
      loadLogs(currentPage.value - 1);
    } else {
      loadLogs(currentPage.value);
    }
  } catch (error: any) {
    console.error('删除失败:', error);
    const message = error.response?.data?.message || error.message || '删除失败';
    alert(message);
  }
};

const getStatusClass = (status?: string) => {
  switch (status) {
    case 'OPEN':
      return 'bg-blue-100 text-blue-800';
    case 'COMPLETED':
      return 'bg-green-100 text-green-800';
    default:
      return 'bg-gray-100 text-gray-800';
  }
};

onMounted(() => {
  loadUsers();
  loadLogs();
});
</script>

<style scoped>
/* 可根据需要添加额外样式 */
</style>
