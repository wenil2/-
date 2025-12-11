<template>
  <div class="min-h-screen bg-primary-50">
    <header class="bg-white shadow-sm">
      <div class="max-w-4xl mx-auto flex items-center justify-between p-6">
        <div>
          <p class="text-sm text-gray-500">个人中心</p>
          <h1 class="text-2xl font-semibold text-primary-700">资料与安全</h1>
        </div>
        <router-link :to="homePath" class="text-sm text-primary-600">返回首页</router-link>
      </div>
    </header>

    <main class="max-w-4xl mx-auto py-10 space-y-8">
      <section class="bg-white rounded-2xl shadow p-6 border border-primary-100">
        <div class="flex flex-col md:flex-row md:items-center gap-6">
          <div class="relative">
            <img
              v-if="avatarUrl"
              :src="avatarUrl"
              class="h-28 w-28 rounded-full object-cover border border-primary-100"
              alt="avatar"
            />
            <div
              v-else
              class="h-28 w-28 rounded-full bg-primary-100 text-primary-700 flex items-center justify-center text-2xl font-semibold"
            >
              {{ initials }}
            </div>
            <button class="btn-secondary mt-3 w-full" type="button" @click="triggerFile" :disabled="uploading">
              {{ uploading ? '上传中...' : '更换头像' }}
            </button>
            <input ref="fileInput" type="file" class="hidden" accept="image/*" @change="onFileChange" />
          </div>
          <div class="flex-1 text-sm text-gray-500">
            <p>支持 JPG/PNG，大小不超过 2MB。</p>
            <p>头像会显示在聊天与任务功能中。</p>
          </div>
        </div>
      </section>

      <section class="bg-white rounded-2xl shadow p-6 border border-primary-100">
        <h2 class="text-lg font-semibold text-primary-700 mb-4">基础信息</h2>
        <form class="space-y-4" @submit.prevent="saveProfile">
          <label class="block">
            <span class="label">姓名</span>
            <input v-model="form.fullName" class="input" required />
          </label>
          <label class="block">
            <span class="label">手机号</span>
            <input v-model="form.phone" class="input" required />
          </label>
          <label class="block">
            <span class="label">重置密码</span>
            <input v-model="form.password" type="password" class="input" placeholder="留空则不修改" />
          </label>
          <div class="text-sm text-gray-500">修改后需重新登录以使用新密码。</div>
          <button class="btn" type="submit" :disabled="saving">{{ saving ? '保存中...' : '保存修改' }}</button>
        </form>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue';
import { useAuthStore } from '../stores/auth';
import { updateProfile, uploadAvatar } from '../api/auth';

const auth = useAuthStore();
const form = reactive({
  fullName: auth.profile?.fullName ?? '',
  phone: auth.profile?.phone ?? '',
  password: ''
});
const saving = ref(false);
const uploading = ref(false);
const fileInput = ref<HTMLInputElement | null>(null);
const homePath = computed(() => (auth.role === 'ADMIN' ? '/admin' : '/employee'));

watch(
  () => auth.profile,
  (profile) => {
    if (profile) {
      form.fullName = profile.fullName;
      form.phone = profile.phone;
    }
  },
  { immediate: true }
);

const avatarUrl = computed(() => auth.profile?.avatarUrl);
const initials = computed(() => auth.profile?.fullName?.slice(0, 1) ?? '用户');

function triggerFile() {
  fileInput.value?.click();
}

async function onFileChange(event: Event) {
  const target = event.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file) return;
  if (file.size > 2 * 1024 * 1024) {
    alert('文件过大，请选择 2MB 内图片');
    target.value = '';
    return;
  }
  uploading.value = true;
  try {
    const profile = await uploadAvatar(file);
    auth.profile = profile;
    alert('头像已更新');
  } catch (error) {
    console.error(error);
    alert('上传失败，请稍后重试');
  } finally {
    uploading.value = false;
    target.value = '';
  }
}

async function saveProfile() {
  saving.value = true;
  try {
    const payload: Record<string, string> = {
      fullName: form.fullName,
      phone: form.phone
    };
    if (form.password) {
      payload.password = form.password;
    }
    const profile = await updateProfile(payload);
    auth.profile = profile;
    form.password = '';
    alert('资料已保存');
  } catch (error) {
    console.error(error);
    alert('保存失败，请稍后再试');
  } finally {
    saving.value = false;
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
  @apply bg-primary-600 text-white px-6 py-2 rounded-lg font-semibold hover:bg-primary-700 transition;
}
.btn-secondary {
  @apply border border-primary-200 text-primary-600 px-4 py-2 rounded-lg hover:bg-primary-50;
}
</style>
