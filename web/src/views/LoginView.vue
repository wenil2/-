<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-50 to-white">
    <div class="bg-white shadow-xl rounded-2xl p-10 w-full max-w-md border border-primary-100">
      <h1 class="text-2xl font-bold text-primary-700 text-center mb-8">移动日志系统</h1>
      <form @submit.prevent="handleLogin" class="space-y-6">
        <div>
          <label class="block text-sm font-medium text-gray-600">用户名</label>
          <input v-model="form.username" type="text" class="input" placeholder="请输入用户名" required />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-600">密码</label>
          <input v-model="form.password" type="password" class="input" placeholder="请输入密码" required />
        </div>
        <p v-if="error" class="text-sm text-red-500">{{ error }}</p>
        <button type="submit" class="btn w-full" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';

const router = useRouter();
const auth = useAuthStore();

const form = reactive({
  username: '',
  password: ''
});

const loading = computed(() => auth.loading);
const error = computed(() => auth.error);

async function handleLogin() {
  try {
    await auth.login(form);
    router.push(auth.role === 'ADMIN' ? '/admin' : '/employee');
  } catch (err) {
    console.error(err);
  }
}
</script>

<style scoped>
.input {
  @apply mt-1 w-full border border-primary-100 rounded-lg px-4 py-2 focus:outline-none focus:ring-2 focus:ring-primary-400;
}
.btn {
  @apply bg-primary-600 text-white py-2 rounded-lg font-semibold hover:bg-primary-700 transition;
}
</style>
