<template>
  <div class="relative">
    <label v-if="label" class="block text-sm font-medium text-gray-700 mb-1">
      {{ label }}
      <span v-if="required" class="text-red-500">*</span>
    </label>
    <div class="relative">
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
    </div>

    <!-- 下拉列表 -->
    <div
      v-if="showDropdown && filteredLocations.length > 0"
      class="absolute z-50 w-full mt-1 bg-white border border-gray-300 rounded-md shadow-lg max-h-60 overflow-auto"
    >
      <div
        v-for="location in filteredLocations"
        :key="location.id"
        @mousedown.prevent="selectLocation(location)"
        class="px-3 py-2 hover:bg-gray-100 cursor-pointer flex items-center justify-between"
      >
        <div>
          <span class="font-medium">{{ location.name }}</span>
          <span v-if="location.parentId" class="text-xs text-gray-500 ml-2">
            {{ getLevelLabel(location.level) }}
          </span>
        </div>
      </div>
    </div>

    <!-- 无结果提示 -->
    <div
      v-if="showDropdown && searchQuery && filteredLocations.length === 0"
      class="absolute z-50 w-full mt-1 bg-white border border-gray-300 rounded-md shadow-lg p-3 text-center text-gray-500"
    >
      未找到匹配的地点
    </div>

    <p v-if="error" class="mt-1 text-sm text-red-500">{{ error }}</p>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { get } from '@/api/request'

interface Location {
  id: number
  name: string
  parentId: number | null
  level: string
  latitude: number | null
  longitude: number | null
  active: boolean
  displayOrder: number
}

const props = withDefaults(
  defineProps<{
    modelValue: string
    label?: string
    placeholder?: string
    required?: boolean
    error?: string
  }>(),
  {
    label: '',
    placeholder: '请选择或搜索地点',
    required: false,
    error: ''
  }
)

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()

const searchQuery = ref('')
const showDropdown = ref(false)
const allLocations = ref<Location[]>([])
const filteredLocations = ref<Location[]>([])
let searchTimeout: number | null = null

const getLevelLabel = (level: string) => {
  const labels: Record<string, string> = {
    CITY: '市',
    DISTRICT: '区/市',
    TOWN: '镇/街道'
  }
  return labels[level] || ''
}

const handleSearch = () => {
  if (searchTimeout) {
    clearTimeout(searchTimeout)
  }

  searchTimeout = window.setTimeout(async () => {
    if (searchQuery.value.trim()) {
      try {
        const response = await get<Location[]>(
          `/locations/search?keyword=${encodeURIComponent(searchQuery.value)}`
        )
        filteredLocations.value = response
        showDropdown.value = true
      } catch (error) {
        console.error('搜索地点失败:', error)
        filteredLocations.value = []
      }
    } else {
      filteredLocations.value = allLocations.value
      showDropdown.value = true
    }
  }, 300)
}

const selectLocation = (location: Location) => {
  searchQuery.value = location.name
  emit('update:modelValue', location.name)
  showDropdown.value = false
}

const handleBlur = () => {
  setTimeout(() => {
    showDropdown.value = false
  }, 200)
}

const loadAllLocations = async () => {
  try {
    const response = await get<Location[]>('/locations')
    allLocations.value = response
  } catch (error) {
    console.error('加载地点列表失败:', error)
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
  loadAllLocations()
  if (props.modelValue) {
    searchQuery.value = props.modelValue
  }
})
</script>
