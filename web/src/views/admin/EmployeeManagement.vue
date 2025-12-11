<template>
  <div class="employee-management">
    <!-- 搜索和操作栏 -->
    <div class="bg-white rounded-lg shadow-md p-6 mb-6">
      <div class="flex flex-wrap gap-4 items-end">
        <div class="flex-1 min-w-[200px]">
          <label class="block text-sm font-medium text-gray-700 mb-2">搜索</label>
          <input
            v-model="searchForm.keyword"
            type="text"
            placeholder="搜索用户名或姓名"
            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            @keyup.enter="loadUsers"
          />
        </div>
        
        <div class="w-40">
          <label class="block text-sm font-medium text-gray-700 mb-2">角色</label>
          <select
            v-model="searchForm.role"
            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
            @change="loadUsers"
          >
            <option :value="undefined">全部角色</option>
            <option value="ADMIN">管理员</option>
            <option value="EMPLOYEE">员工</option>
          </select>
        </div>
        
        <div class="w-40">
          <label class="block text-sm font-medium text-gray-700 mb-2">状态</label>
          <select
            v-model="searchForm.enabled"
            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
            @change="loadUsers"
          >
            <option :value="undefined">全部状态</option>
            <option :value="true">启用</option>
            <option :value="false">禁用</option>
          </select>
        </div>
        
        <button
          @click="loadUsers"
          class="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
        >
          搜索
        </button>
        
        <button
          @click="openCreateDialog"
          class="px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition"
        >
          + 添加员工
        </button>
      </div>
    </div>

    <!-- 员工列表 -->
    <div class="bg-white rounded-lg shadow-md overflow-hidden">
      <table class="min-w-full divide-y divide-gray-200">
        <thead class="bg-gray-50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">用户名</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">姓名</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">角色</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">手机号</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-200">
          <tr v-if="loading" class="text-center">
            <td colspan="7" class="px-6 py-8 text-gray-500">加载中...</td>
          </tr>
          <tr v-else-if="users.length === 0" class="text-center">
            <td colspan="7" class="px-6 py-8 text-gray-500">暂无数据</td>
          </tr>
          <tr v-else v-for="user in users" :key="user.id" class="hover:bg-gray-50">
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ user.id }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ user.username }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ user.fullName }}</td>
            <td class="px-6 py-4 whitespace-nowrap">
              <span
                :class="user.role === 'ADMIN' ? 'bg-purple-100 text-purple-800' : 'bg-blue-100 text-blue-800'"
                class="px-2 py-1 text-xs font-semibold rounded-full"
              >
                {{ user.role === 'ADMIN' ? '管理员' : '员工' }}
              </span>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ user.phone || '-' }}</td>
            <td class="px-6 py-4 whitespace-nowrap">
              <span
                :class="user.enabled ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'"
                class="px-2 py-1 text-xs font-semibold rounded-full"
              >
                {{ user.enabled ? '启用' : '禁用' }}
              </span>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm space-x-2">
              <button
                @click="openEditDialog(user)"
                class="text-blue-600 hover:text-blue-800 font-medium"
              >
                编辑
              </button>
              <button
                @click="confirmDelete(user)"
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

    <!-- 添加/编辑对话框 -->
    <div v-if="showDialog" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white rounded-lg shadow-xl w-full max-w-md p-6">
        <h3 class="text-lg font-semibold text-gray-800 mb-4">
          {{ isEditMode ? '编辑员工' : '添加员工' }}
        </h3>
        
        <form @submit.prevent="submitForm" class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              用户名 <span class="text-red-500">*</span>
            </label>
            <input
              v-model="formData.username"
              :disabled="isEditMode"
              type="text"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 disabled:bg-gray-100"
            />
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              密码 <span v-if="!isEditMode" class="text-red-500">*</span>
              <span v-else class="text-gray-500 text-xs">(留空则不修改)</span>
            </label>
            <input
              v-model="formData.password"
              type="password"
              :required="!isEditMode"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
            />
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              真实姓名 <span class="text-red-500">*</span>
            </label>
            <input
              v-model="formData.fullName"
              type="text"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
            />
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              角色 <span class="text-red-500">*</span>
            </label>
            <select
              v-model="formData.role"
              required
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
            >
              <option value="">请选择角色</option>
              <option value="ADMIN">管理员</option>
              <option value="EMPLOYEE">员工</option>
            </select>
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">手机号</label>
            <input
              v-model="formData.phone"
              type="tel"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
            />
          </div>
          
          <div class="flex items-center">
            <input
              v-model="formData.enabled"
              type="checkbox"
              id="enabled"
              class="w-4 h-4 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
            />
            <label for="enabled" class="ml-2 text-sm text-gray-700">启用账号</label>
          </div>
          
          <div class="flex gap-3 pt-4">
            <button
              type="button"
              @click="closeDialog"
              class="flex-1 px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50"
            >
              取消
            </button>
            <button
              type="submit"
              :disabled="submitting"
              class="flex-1 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50"
            >
              {{ submitting ? '提交中...' : '确定' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { get, post, put, del } from '@/api/request';

interface User {
  id: number;
  username: string;
  fullName: string;
  role: string;
  phone?: string;
  enabled: boolean;
}

interface PageResponse {
  content: User[];
  totalElements: number;
  totalPages: number;
  number: number;
}

const loading = ref(false);
const users = ref<User[]>([]);
const currentPage = ref(0);
const totalPages = ref(0);
const totalElements = ref(0);

const searchForm = reactive({
  keyword: '',
  role: undefined as string | undefined,
  enabled: undefined as boolean | undefined,
});

const showDialog = ref(false);
const isEditMode = ref(false);
const submitting = ref(false);
const editingUserId = ref<number | null>(null);

const formData = reactive({
  username: '',
  password: '',
  fullName: '',
  role: '',
  phone: '',
  enabled: true,
});

const loadUsers = async (page = 0) => {
  try {
    loading.value = true;
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', '10');
    
    if (searchForm.keyword) {
      params.append('keyword', searchForm.keyword);
    }
    if (searchForm.role) {
      params.append('role', searchForm.role);
    }
    if (searchForm.enabled !== undefined) {
      params.append('enabled', searchForm.enabled.toString());
    }
    
    const response: PageResponse = await get(`/users?${params.toString()}`);
    users.value = response.content;
    currentPage.value = response.number;
    totalPages.value = response.totalPages;
    totalElements.value = response.totalElements;
  } catch (error) {
    console.error('加载员工列表失败:', error);
    alert('加载员工列表失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

const goToPage = (page: number) => {
  if (page >= 0 && page < totalPages.value) {
    loadUsers(page);
  }
};

const openCreateDialog = () => {
  isEditMode.value = false;
  editingUserId.value = null;
  resetForm();
  showDialog.value = true;
};

const openEditDialog = (user: User) => {
  isEditMode.value = true;
  editingUserId.value = user.id;
  formData.username = user.username;
  formData.password = '';
  formData.fullName = user.fullName;
  formData.role = user.role;
  formData.phone = user.phone || '';
  formData.enabled = user.enabled;
  showDialog.value = true;
};

const closeDialog = () => {
  showDialog.value = false;
  resetForm();
};

const resetForm = () => {
  formData.username = '';
  formData.password = '';
  formData.fullName = '';
  formData.role = '';
  formData.phone = '';
  formData.enabled = true;
};

const submitForm = async () => {
  try {
    submitting.value = true;
    
    if (isEditMode.value && editingUserId.value) {
      // 编辑模式
      const updateData: any = {
        fullName: formData.fullName,
        role: formData.role,
        phone: formData.phone,
        enabled: formData.enabled,
      };
      
      if (formData.password) {
        updateData.password = formData.password;
      }
      
      await put(`/users/${editingUserId.value}`, updateData);
      alert('员工信息更新成功');
    } else {
      // 创建模式
      await post('/users', {
        username: formData.username,
        password: formData.password,
        fullName: formData.fullName,
        role: formData.role,
        phone: formData.phone,
        enabled: formData.enabled,
      });
      alert('员工添加成功');
    }
    
    closeDialog();
    loadUsers(currentPage.value);
  } catch (error: any) {
    console.error('提交失败:', error);
    const message = error.response?.data?.message || error.message || '操作失败';
    alert(message);
  } finally {
    submitting.value = false;
  }
};

const confirmDelete = async (user: User) => {
  if (!confirm(`确定要删除员工 "${user.fullName}" 吗？此操作不可撤销。`)) {
    return;
  }
  
  try {
    await del(`/users/${user.id}`);
    alert('员工删除成功');
    
    // 如果当前页只有一条数据且不是第一页，则返回上一页
    if (users.value.length === 1 && currentPage.value > 0) {
      loadUsers(currentPage.value - 1);
    } else {
      loadUsers(currentPage.value);
    }
  } catch (error: any) {
    console.error('删除失败:', error);
    const message = error.response?.data?.message || error.message || '删除失败';
    alert(message);
  }
};

onMounted(() => {
  loadUsers();
});
</script>

<style scoped>
/* 可根据需要添加额外样式 */
</style>
