<template>
  <div class="space-y-2">
    <label v-if="label" class="block text-sm font-medium text-gray-700">
      {{ label }}
      <span v-if="required" class="text-red-500">*</span>
    </label>

    <div class="flex gap-2">
      <div class="relative flex-1">
        <input
          v-model="searchQuery"
          type="text"
          :placeholder="placeholder"
          @input="handleSearch"
          @focus="showDropdown = true"
          @blur="handleBlur"
          class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
          :class="{ 'border-red-500': error }"
        />
        <svg
          class="absolute right-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-gray-400"
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            stroke-width="2"
            d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"
          />
        </svg>

        <!-- 下拉列表 -->
        <div
          v-if="showDropdown && filteredProjects.length > 0"
          class="absolute z-50 w-full mt-1 bg-white border border-gray-300 rounded-md shadow-lg max-h-60 overflow-auto"
        >
          <div
            v-for="project in filteredProjects"
            :key="project.id"
            @mousedown.prevent="selectProject(project)"
            class="px-3 py-2 hover:bg-gray-100 cursor-pointer"
          >
            <div class="flex items-center justify-between">
              <div>
                <span class="font-medium">{{ project.name }}</span>
                <span class="text-xs text-gray-500 ml-2">{{ project.projectCode }}</span>
              </div>
              <span
                v-if="project.status === 'PENDING_APPROVAL'"
                class="px-2 py-1 text-xs bg-yellow-100 text-yellow-800 rounded"
              >
                待审核
              </span>
              <span
                v-else-if="project.status === 'IN_PROGRESS'"
                class="px-2 py-1 text-xs bg-green-100 text-green-800 rounded"
              >
                进行中
              </span>
            </div>
          </div>
        </div>

        <!-- 无结果提示 -->
        <div
          v-if="showDropdown && searchQuery && filteredProjects.length === 0"
          class="absolute z-50 w-full mt-1 bg-white border border-gray-300 rounded-md shadow-lg p-3 text-center text-gray-500"
        >
          未找到匹配的项目
        </div>
      </div>

      <button
        v-if="allowCreate"
        @click="showCreateDialog = true"
        type="button"
        class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-500 whitespace-nowrap"
      >
        新建项目
      </button>
    </div>

    <p v-if="error" class="text-sm text-red-500">{{ error }}</p>

    <!-- 新建项目对话框 -->
    <div
      v-if="showCreateDialog"
      class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
      @click.self="showCreateDialog = false"
    >
      <div class="bg-white rounded-lg p-6 w-full max-w-2xl max-h-[90vh] overflow-y-auto">
        <h3 class="text-xl font-semibold mb-4">新建项目申请</h3>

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
              {{ creating ? '提交中...' : '提交申请' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { get, post } from '@/api/request'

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

interface NewProjectRequest {
  name: string
  description?: string
  managerId?: number
  clientName?: string
  priority: string
  startDate?: string
  expectedEndDate?: string
}

const props = withDefaults(
  defineProps<{
    modelValue: string
    label?: string
    placeholder?: string
    required?: boolean
    error?: string
    allowCreate?: boolean
  }>(),
  {
    label: '',
    placeholder: '请选择或搜索项目',
    required: false,
    error: '',
    allowCreate: false
  }
)

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
  (e: 'projectCreated'): void
}>()

const searchQuery = ref('')
const showDropdown = ref(false)
const showCreateDialog = ref(false)
const creating = ref(false)
const allProjects = ref<Project[]>([])
const filteredProjects = ref<Project[]>([])
let searchTimeout: number | null = null

const newProject = ref<NewProjectRequest>({
  name: '',
  description: '',
  clientName: '',
  priority: 'MEDIUM',
  startDate: '',
  expectedEndDate: ''
})

const handleSearch = () => {
  if (searchTimeout) {
    clearTimeout(searchTimeout)
  }

  searchTimeout = window.setTimeout(async () => {
    if (searchQuery.value.trim()) {
      try {
        const response = await get<Project[]>(
          `/projects/selection?keyword=${encodeURIComponent(searchQuery.value)}`
        )
        filteredProjects.value = response
        showDropdown.value = true
      } catch (error) {
        console.error('搜索项目失败:', error)
        filteredProjects.value = []
      }
    } else {
      filteredProjects.value = allProjects.value.filter(
        (p) => p.status !== 'PENDING_APPROVAL'
      )
      showDropdown.value = true
    }
  }, 300)
}

const selectProject = (project: Project) => {
  searchQuery.value = project.name
  emit('update:modelValue', project.name)
  showDropdown.value = false
}

const handleBlur = () => {
  setTimeout(() => {
    showDropdown.value = false
  }, 200)
}

const handleCreateProject = async () => {
  if (!newProject.value.name) {
    return
  }

  creating.value = true
  try {
    // 清理空字符串为 undefined,避免后端验证错误
    const requestData = {
      ...newProject.value,
      startDate: newProject.value.startDate || undefined,
      expectedEndDate: newProject.value.expectedEndDate || undefined
    }
    
    await post('/projects/request', requestData)
    
    // 重置表单
    newProject.value = {
      name: '',
      description: '',
      clientName: '',
      priority: 'MEDIUM',
      startDate: '',
      expectedEndDate: ''
    }
    
    showCreateDialog.value = false
    
    // 刷新项目列表
    await loadAllProjects()
    
    emit('projectCreated')
    
    alert('项目申请已提交,等待管理员审核')
  } catch (error: any) {
    console.error('创建项目失败:', error)
    alert(error.response?.data?.message || '创建项目失败')
  } finally {
    creating.value = false
  }
}

const loadAllProjects = async () => {
  try {
    const response = await get<Project[]>('/projects')
    allProjects.value = response.filter((p) => p.status !== 'PENDING_APPROVAL')
  } catch (error) {
    console.error('加载项目列表失败:', error)
  }
}

watch(
  () => props.modelValue,
  (newValue) => {
    if (newValue !== searchQuery.value) {
      searchQuery.value = newValue
    }
  }
)

onMounted(() => {
  loadAllProjects()
  if (props.modelValue) {
    searchQuery.value = props.modelValue
  }
})
</script>
