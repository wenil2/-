<template>
  <div class="space-y-6">
    <!-- 页面标题 -->
    <div class="flex justify-between items-center">
      <h1 class="text-2xl font-bold text-gray-900">项目管理</h1>
      <button
        @click="showCreateDialog = true"
        class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-500"
      >
        新建项目
      </button>
    </div>

    <!-- 标签页 -->
    <div class="bg-white rounded-lg shadow-sm border border-gray-200">
      <div class="border-b border-gray-200">
        <nav class="flex -mb-px">
          <button
            @click="activeTab = 'all'"
            :class="[
              'px-6 py-3 text-sm font-medium border-b-2 transition-colors',
              activeTab === 'all'
                ? 'border-primary-600 text-primary-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            ]"
          >
            所有项目
          </button>
          <button
            @click="activeTab = 'pending'"
            :class="[
              'px-6 py-3 text-sm font-medium border-b-2 transition-colors relative',
              activeTab === 'pending'
                ? 'border-primary-600 text-primary-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            ]"
          >
            待审核
            <span
              v-if="pendingCount > 0"
              class="ml-2 px-2 py-1 text-xs bg-red-500 text-white rounded-full"
            >
              {{ pendingCount }}
            </span>
          </button>
        </nav>
      </div>

      <!-- 搜索和筛选 -->
      <div class="p-4 border-b border-gray-200 space-y-4">
        <div class="flex gap-4">
          <input
            v-model="searchKeyword"
            @input="handleSearch"
            type="text"
            placeholder="搜索项目名称或编号..."
            class="flex-1 px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
          />
          <select
            v-if="activeTab === 'all'"
            v-model="statusFilter"
            @change="handleSearch"
            class="px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
          >
            <option value="">全部状态</option>
            <option value="NOT_STARTED">未开始</option>
            <option value="IN_PROGRESS">进行中</option>
            <option value="COMPLETED">已完成</option>
            <option value="ARCHIVED">已归档</option>
          </select>
        </div>
      </div>

      <!-- 项目列表 -->
      <div v-if="loading" class="p-8 text-center text-gray-500">加载中...</div>
      <div v-else-if="projects.length === 0" class="p-8 text-center text-gray-500">
        暂无项目
      </div>
      <div v-else class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
          <thead class="bg-gray-50">
            <tr>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                项目编号
              </th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                项目名称
              </th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                状态
              </th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                负责人
              </th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                客户
              </th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                优先级
              </th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                创建时间
              </th>
              <th class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                操作
              </th>
            </tr>
          </thead>
          <tbody class="bg-white divide-y divide-gray-200">
            <tr v-for="project in projects" :key="project.id" class="hover:bg-gray-50">
              <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                {{ project.projectCode }}
              </td>
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                {{ project.name }}
              </td>
              <td class="px-6 py-4 whitespace-nowrap">
                <span :class="getStatusClass(project.status)">
                  {{ getStatusLabel(project.status) }}
                </span>
              </td>
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {{ project.managerName || '-' }}
              </td>
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {{ project.clientName || '-' }}
              </td>
              <td class="px-6 py-4 whitespace-nowrap">
                <span :class="getPriorityClass(project.priority)">
                  {{ getPriorityLabel(project.priority) }}
                </span>
              </td>
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {{ formatDate(project.createdAt) }}
              </td>
              <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-2">
                <button
                  v-if="project.status === 'PENDING_APPROVAL'"
                  @click="showApprovalDialog(project)"
                  class="text-green-600 hover:text-green-900"
                >
                  审核
                </button>
                <button
                  @click="viewProject(project)"
                  class="text-primary-600 hover:text-primary-900"
                >
                  查看
                </button>
                <button
                  v-if="project.status !== 'PENDING_APPROVAL'"
                  @click="editProject(project)"
                  class="text-blue-600 hover:text-blue-900"
                >
                  编辑
                </button>
                <button
                  @click="deleteProject(project)"
                  class="text-red-600 hover:text-red-900"
                >
                  删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div
        v-if="totalPages > 1"
        class="px-6 py-4 border-t border-gray-200 flex items-center justify-between"
      >
        <div class="text-sm text-gray-500">
          共 {{ totalElements }} 个项目
        </div>
        <div class="flex gap-2">
          <button
            v-for="page in totalPages"
            :key="page"
            @click="goToPage(page - 1)"
            :class="[
              'px-3 py-1 rounded-md text-sm',
              currentPage === page - 1
                ? 'bg-primary-600 text-white'
                : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
            ]"
          >
            {{ page }}
          </button>
        </div>
      </div>
    </div>

    <!-- 新建项目对话框 -->
    <div
      v-if="showCreateDialog"
      class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
      @click.self="showCreateDialog = false"
    >
      <div class="bg-white rounded-lg p-6 w-full max-w-2xl max-h-[90vh] overflow-y-auto">
        <h3 class="text-xl font-semibold mb-4">新建项目</h3>
        <form @submit.prevent="handleCreateProject" class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              项目名称 <span class="text-red-500">*</span>
            </label>
            <input
              v-model="newProject.name"
              type="text"
              required
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">项目描述</label>
            <textarea
              v-model="newProject.description"
              rows="3"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">客户名称</label>
            <input
              v-model="newProject.clientName"
              type="text"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
            />
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">优先级</label>
              <select
                v-model="newProject.priority"
                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
              >
                <option value="LOW">低</option>
                <option value="MEDIUM">中</option>
                <option value="HIGH">高</option>
              </select>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">预计开始日期</label>
              <input
                v-model="newProject.startDate"
                type="date"
                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
              />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">预计结束日期</label>
            <input
              v-model="newProject.expectedEndDate"
              type="date"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
            />
          </div>

          <div class="flex justify-end gap-3 pt-4">
            <button
              type="button"
              @click="showCreateDialog = false"
              class="px-4 py-2 border border-gray-300 rounded-md hover:bg-gray-50"
            >
              取消
            </button>
            <button
              type="submit"
              :disabled="creating"
              class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 disabled:opacity-50"
            >
              {{ creating ? '创建中...' : '创建项目' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 审核对话框 -->
    <div
      v-if="showApprovalDialogFlag && selectedProject"
      class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
      @click.self="showApprovalDialogFlag = false"
    >
      <div class="bg-white rounded-lg p-6 w-full max-w-lg">
        <h3 class="text-xl font-semibold mb-4">审核项目</h3>
        
        <div class="space-y-3 mb-6">
          <div>
            <span class="text-sm text-gray-500">项目名称:</span>
            <span class="ml-2 font-medium">{{ selectedProject.name }}</span>
          </div>
          <div>
            <span class="text-sm text-gray-500">项目编号:</span>
            <span class="ml-2 font-medium">{{ selectedProject.projectCode }}</span>
          </div>
          <div v-if="selectedProject.description">
            <span class="text-sm text-gray-500">项目描述:</span>
            <p class="mt-1 text-sm">{{ selectedProject.description }}</p>
          </div>
          <div>
            <span class="text-sm text-gray-500">申请人:</span>
            <span class="ml-2">{{ selectedProject.createdByName }}</span>
          </div>
        </div>

        <form @submit.prevent="handleApproval" class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">审核意见</label>
            <textarea
              v-model="approvalReason"
              rows="3"
              placeholder="请输入审核意见(可选)"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
            />
          </div>

          <div class="flex justify-end gap-3">
            <button
              type="button"
              @click="showApprovalDialogFlag = false"
              class="px-4 py-2 border border-gray-300 rounded-md hover:bg-gray-50"
            >
              取消
            </button>
            <button
              type="button"
              @click="handleApproval(false)"
              :disabled="approving"
              class="px-4 py-2 bg-red-600 text-white rounded-md hover:bg-red-700 disabled:opacity-50"
            >
              拒绝
            </button>
            <button
              type="button"
              @click="handleApproval(true)"
              :disabled="approving"
              class="px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 disabled:opacity-50"
            >
              批准
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 查看详情对话框 -->
    <div
      v-if="showDetailDialog && selectedProject"
      class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
      @click.self="showDetailDialog = false"
    >
      <div class="bg-white rounded-lg p-6 w-full max-w-2xl max-h-[90vh] overflow-y-auto">
        <h3 class="text-xl font-semibold mb-4">项目详情</h3>
        
        <div class="space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="text-sm text-gray-500">项目编号</label>
              <p class="font-medium">{{ selectedProject.projectCode }}</p>
            </div>
            <div>
              <label class="text-sm text-gray-500">项目名称</label>
              <p class="font-medium">{{ selectedProject.name }}</p>
            </div>
            <div>
              <label class="text-sm text-gray-500">状态</label>
              <span :class="getStatusClass(selectedProject.status)">
                {{ getStatusLabel(selectedProject.status) }}
              </span>
            </div>
            <div>
              <label class="text-sm text-gray-500">优先级</label>
              <span :class="getPriorityClass(selectedProject.priority)">
                {{ getPriorityLabel(selectedProject.priority) }}
              </span>
            </div>
            <div>
              <label class="text-sm text-gray-500">负责人</label>
              <p>{{ selectedProject.managerName || '-' }}</p>
            </div>
            <div>
              <label class="text-sm text-gray-500">客户名称</label>
              <p>{{ selectedProject.clientName || '-' }}</p>
            </div>
            <div>
              <label class="text-sm text-gray-500">开始日期</label>
              <p>{{ selectedProject.startDate || '-' }}</p>
            </div>
            <div>
              <label class="text-sm text-gray-500">预计结束日期</label>
              <p>{{ selectedProject.expectedEndDate || '-' }}</p>
            </div>
          </div>
          
          <div v-if="selectedProject.description">
            <label class="text-sm text-gray-500">项目描述</label>
            <p class="mt-1">{{ selectedProject.description }}</p>
          </div>
        </div>

        <div class="flex justify-end mt-6">
          <button
            @click="showDetailDialog = false"
            class="px-4 py-2 bg-gray-200 text-gray-700 rounded-md hover:bg-gray-300"
          >
            关闭
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { get, post, put, del } from '@/api/request'

interface Project {
  id: number
  projectCode: string
  name: string
  status: string
  description?: string
  managerId?: number
  managerName?: string
  createdById?: number
  createdByName?: string
  clientName?: string
  priority?: string
  startDate?: string
  expectedEndDate?: string
  actualEndDate?: string
  createdAt?: string
  updatedAt?: string
  active: boolean
}

interface PageResponse {
  content: Project[]
  totalElements: number
  totalPages: number
  number: number
}

const activeTab = ref('all')
const projects = ref<Project[]>([])
const loading = ref(false)
const searchKeyword = ref('')
const statusFilter = ref('')
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)

const showCreateDialog = ref(false)
const showApprovalDialogFlag = ref(false)
const showDetailDialog = ref(false)
const selectedProject = ref<Project | null>(null)
const creating = ref(false)
const approving = ref(false)
const approvalReason = ref('')

const newProject = ref({
  name: '',
  description: '',
  clientName: '',
  priority: 'MEDIUM',
  startDate: '',
  expectedEndDate: ''
})

const pendingCount = computed(() => {
  return projects.value.filter((p) => p.status === 'PENDING_APPROVAL').length
})

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    NOT_STARTED: '未开始',
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成',
    ARCHIVED: '已归档',
    PENDING_APPROVAL: '待审核'
  }
  return labels[status] || status
}

const getStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    NOT_STARTED: 'px-2 py-1 text-xs bg-gray-100 text-gray-800 rounded',
    IN_PROGRESS: 'px-2 py-1 text-xs bg-blue-100 text-blue-800 rounded',
    COMPLETED: 'px-2 py-1 text-xs bg-green-100 text-green-800 rounded',
    ARCHIVED: 'px-2 py-1 text-xs bg-gray-100 text-gray-500 rounded',
    PENDING_APPROVAL: 'px-2 py-1 text-xs bg-yellow-100 text-yellow-800 rounded'
  }
  return classes[status] || 'px-2 py-1 text-xs bg-gray-100 text-gray-800 rounded'
}

const getPriorityLabel = (priority?: string) => {
  const labels: Record<string, string> = {
    LOW: '低',
    MEDIUM: '中',
    HIGH: '高'
  }
  return priority ? labels[priority] || priority : '-'
}

const getPriorityClass = (priority?: string) => {
  const classes: Record<string, string> = {
    LOW: 'px-2 py-1 text-xs bg-green-100 text-green-800 rounded',
    MEDIUM: 'px-2 py-1 text-xs bg-yellow-100 text-yellow-800 rounded',
    HIGH: 'px-2 py-1 text-xs bg-red-100 text-red-800 rounded'
  }
  return priority ? classes[priority] || 'px-2 py-1 text-xs bg-gray-100 text-gray-800 rounded' : ''
}

const formatDate = (dateStr?: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

let searchTimeout: number | null = null

const handleSearch = () => {
  if (searchTimeout) {
    clearTimeout(searchTimeout)
  }
  searchTimeout = window.setTimeout(() => {
    currentPage.value = 0
    loadProjects()
  }, 300)
}

const loadProjects = async () => {
  loading.value = true
  try {
    if (activeTab.value === 'pending') {
      // 加载待审核项目
      const response = await get<Project[]>('/projects')
      projects.value = response.filter((p) => p.status === 'PENDING_APPROVAL')
      totalElements.value = projects.value.length
      totalPages.value = 1
    } else {
      // 加载所有项目(分页)
      const params = new URLSearchParams()
      if (searchKeyword.value) {
        params.append('keyword', searchKeyword.value)
      }
      if (statusFilter.value) {
        params.append('status', statusFilter.value)
      }
      params.append('page', currentPage.value.toString())
      params.append('size', '10')

      const response = await get<PageResponse>(`/projects/search?${params.toString()}`)
      projects.value = response.content
      totalElements.value = response.totalElements
      totalPages.value = response.totalPages
    }
  } catch (error) {
    console.error('加载项目失败:', error)
  } finally {
    loading.value = false
  }
}

const goToPage = (page: number) => {
  currentPage.value = page
  loadProjects()
}

const handleCreateProject = async () => {
  if (!newProject.value.name) {
    return
  }

  creating.value = true
  try {
    await post('/projects', newProject.value)
    
    newProject.value = {
      name: '',
      description: '',
      clientName: '',
      priority: 'MEDIUM',
      startDate: '',
      expectedEndDate: ''
    }
    
    showCreateDialog.value = false
    await loadProjects()
    alert('项目创建成功!')
  } catch (error: any) {
    console.error('创建项目失败:', error)
    alert(error.response?.data?.message || '创建项目失败')
  } finally {
    creating.value = false
  }
}

const showApprovalDialog = (project: Project) => {
  selectedProject.value = project
  approvalReason.value = ''
  showApprovalDialogFlag.value = true
}

const handleApproval = async (approved: boolean) => {
  if (!selectedProject.value) return

  approving.value = true
  try {
    await put(`/projects/${selectedProject.value.id}/approve`, {
      approved,
      reason: approvalReason.value
    })
    
    showApprovalDialogFlag.value = false
    await loadProjects()
    alert(approved ? '项目已批准!' : '项目已拒绝!')
  } catch (error: any) {
    console.error('审核失败:', error)
    alert(error.response?.data?.message || '审核失败')
  } finally {
    approving.value = false
  }
}

const viewProject = (project: Project) => {
  selectedProject.value = project
  showDetailDialog.value = true
}

const editProject = (project: Project) => {
  // TODO: 实现编辑功能
  alert('编辑功能开发中...')
}

const deleteProject = async (project: Project) => {
  if (!confirm(`确定要删除项目"${project.name}"吗?`)) {
    return
  }

  try {
    await del(`/projects/${project.id}`)
    await loadProjects()
    alert('项目已删除!')
  } catch (error: any) {
    console.error('删除项目失败:', error)
    alert(error.response?.data?.message || '删除项目失败')
  }
}

onMounted(() => {
  loadProjects()
})

// 监听标签页切换
import { watch } from 'vue'
watch(activeTab, () => {
  currentPage.value = 0
  searchKeyword.value = ''
  statusFilter.value = ''
  loadProjects()
})
</script>
