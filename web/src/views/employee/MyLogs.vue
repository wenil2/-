<template>
  <div class="space-y-6">
    <!-- 搜索和筛选 -->
    <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
      <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">开始日期</label>
          <input
            v-model="searchForm.dateFrom"
            type="date"
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
          />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">结束日期</label>
          <input
            v-model="searchForm.dateTo"
            type="date"
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
          />
        </div>
        <div class="md:col-span-2 flex items-end gap-2">
          <button
            @click="loadLogs"
            class="px-6 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 font-medium"
          >
            查询
          </button>
          <button
            @click="resetSearch"
            class="px-6 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 font-medium"
          >
            重置
          </button>
        </div>
      </div>
    </div>

    <!-- 日志列表 -->
    <div class="bg-white rounded-xl shadow-sm border border-gray-200">
      <div class="p-6 border-b border-gray-200">
        <div class="flex items-center justify-between">
          <h2 class="text-xl font-semibold text-gray-800">我的工作日志</h2>
          <span class="text-sm text-gray-500">共 {{ pagination.total }} 条</span>
        </div>
      </div>

      <div v-if="loading" class="p-12 text-center text-gray-500">加载中...</div>
      <div v-else-if="logs.length === 0" class="p-12 text-center text-gray-500">暂无日志记录</div>
      <div v-else class="divide-y divide-gray-200">
        <div
          v-for="log in logs"
          :key="log.id"
          class="p-6 hover:bg-gray-50 transition-colors"
        >
          <div class="flex items-start justify-between mb-4">
            <div>
              <h3 class="text-lg font-semibold text-gray-800">{{ log.workDate }}</h3>
              <p class="text-sm text-gray-500 mt-1">{{ log.entries.length }} 个工作条目</p>
            </div>
            <div class="flex gap-2">
              <button
                @click="viewDetail(log)"
                class="px-4 py-2 text-primary-600 hover:text-primary-700 font-medium"
              >
                查看
              </button>
              <button
                @click="deleteLog(log.id)"
                class="px-4 py-2 text-red-600 hover:text-red-700 font-medium"
              >
                删除
              </button>
            </div>
          </div>

          <div class="space-y-3">
            <div
              v-for="entry in log.entries"
              :key="entry.id"
              class="border-l-4 border-primary-300 pl-4"
            >
              <div class="flex items-center gap-4 text-sm mb-2">
                <span class="font-medium text-gray-700">{{ entry.project }}</span>
                <span class="text-gray-500">{{ entry.locationLabel }}</span>
                <span class="text-gray-400">{{ entry.startTime }} - {{ entry.endTime }}</span>
              </div>
              <p class="text-sm text-gray-600">{{ entry.content }}</p>
              <p v-if="entry.progressNote" class="text-sm text-gray-500 mt-1">进度: {{ entry.progressNote }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div v-if="pagination.totalPages > 1" class="p-6 border-t border-gray-200 flex items-center justify-between">
        <div class="text-sm text-gray-500">
          第 {{ pagination.currentPage + 1 }} / {{ pagination.totalPages }} 页
        </div>
        <div class="flex gap-2">
          <button
            @click="goToPage(pagination.currentPage - 1)"
            :disabled="pagination.currentPage === 0"
            class="px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            上一页
          </button>
          <button
            @click="goToPage(pagination.currentPage + 1)"
            :disabled="pagination.currentPage >= pagination.totalPages - 1"
            class="px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            下一页
          </button>
        </div>
      </div>
    </div>

    <!-- 详情对话框 -->
    <div v-if="showDetail" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4" @click.self="showDetail = false">
      <div class="bg-white rounded-xl shadow-xl max-w-3xl w-full max-h-[90vh] overflow-auto">
        <div class="p-6 border-b border-gray-200 flex items-center justify-between sticky top-0 bg-white">
          <h3 class="text-xl font-semibold text-gray-800">日志详情</h3>
          <button @click="showDetail = false" class="text-gray-500 hover:text-gray-700">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>
        <div v-if="selectedLog" class="p-6 space-y-6">
          <div>
            <h4 class="text-sm font-medium text-gray-500 mb-1">日期</h4>
            <p class="text-lg text-gray-800">{{ selectedLog.workDate }}</p>
          </div>

          <div>
            <h4 class="text-sm font-medium text-gray-500 mb-3">工作条目 ({{ selectedLog.entries.length }})</h4>
            <div class="space-y-4">
              <div
                v-for="(entry, index) in selectedLog.entries"
                :key="entry.id"
                class="border border-gray-200 rounded-lg p-4"
              >
                <div class="flex items-center justify-between mb-3">
                  <span class="font-medium text-gray-700">条目 {{ index + 1 }}</span>
                  <span class="text-sm text-gray-500">{{ entry.startTime }} - {{ entry.endTime }}</span>
                </div>
                <div class="grid grid-cols-2 gap-4 text-sm mb-3">
                  <div>
                    <span class="text-gray-500">项目:</span>
                    <span class="ml-2 text-gray-800">{{ entry.project }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">地点:</span>
                    <span class="ml-2 text-gray-800">{{ entry.locationLabel }}</span>
                  </div>
                </div>
                <div class="space-y-2 text-sm">
                  <div>
                    <span class="text-gray-500">工作内容:</span>
                    <p class="mt-1 text-gray-800">{{ entry.content }}</p>
                  </div>
                  <div v-if="entry.progressNote">
                    <span class="text-gray-500">进度汇报:</span>
                    <p class="mt-1 text-gray-800">{{ entry.progressNote }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { get, del } from '@/api/request';

const route = useRoute();

const searchForm = ref({
  dateFrom: '',
  dateTo: ''
});

const logs = ref<any[]>([]);
const loading = ref(false);
const showDetail = ref(false);
const selectedLog = ref<any>(null);

const pagination = ref({
  currentPage: 0,
  pageSize: 10,
  total: 0,
  totalPages: 0
});

const loadLogs = async () => {
  try {
    loading.value = true;
    const params = new URLSearchParams();
    params.append('page', pagination.value.currentPage.toString());
    params.append('size', pagination.value.pageSize.toString());
    
    if (searchForm.value.dateFrom) {
      params.append('dateFrom', searchForm.value.dateFrom);
    }
    if (searchForm.value.dateTo) {
      params.append('dateTo', searchForm.value.dateTo);
    }

    const response = await get(`/logs/mine?${params}`);
    logs.value = response.content || [];
    pagination.value.total = response.totalElements || 0;
    pagination.value.totalPages = response.totalPages || 0;
  } catch (error: any) {
    alert('加载失败: ' + (error.response?.data?.message || '网络错误'));
  } finally {
    loading.value = false;
  }
};

const goToPage = (page: number) => {
  pagination.value.currentPage = page;
  loadLogs();
};

const resetSearch = () => {
  searchForm.value = {
    dateFrom: '',
    dateTo: ''
  };
  pagination.value.currentPage = 0;
  loadLogs();
};

const viewDetail = (log: any) => {
  selectedLog.value = log;
  showDetail.value = true;
};

const deleteLog = async (id: number) => {
  if (!confirm('确定要删除这条日志吗?')) return;
  
  try {
    await del(`/logs/${id}`);
    alert('删除成功!');
    loadLogs();
  } catch (error: any) {
    alert('删除失败: ' + (error.response?.data?.message || '网络错误'));
  }
};

onMounted(() => {
  // 如果URL中有date参数,设置日期筛选
  const dateParam = route.query.date as string;
  if (dateParam) {
    searchForm.value.dateFrom = dateParam;
    searchForm.value.dateTo = dateParam;
  }
  loadLogs();
});
</script>
