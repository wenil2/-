import { defineStore } from 'pinia';
import type { LoginPayload, Profile } from '../api/auth';
import { fetchProfile, login } from '../api/auth';

interface AuthState {
  token: string | null;
  profile: Profile | null;
  loading: boolean;
  error: string | null;
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem('access_token'),
    profile: null,
    loading: false,
    error: null
  }),
  getters: {
    isAuthenticated: (state) => Boolean(state.token),
    role: (state) => state.profile?.role
  },
  actions: {
    async login(payload: LoginPayload) {
      this.loading = true;
      this.error = null;
      try {
        const response = await login(payload);
        this.token = response.accessToken;
        this.profile = response.profile;
        localStorage.setItem('access_token', response.accessToken);
      } catch (err) {
        this.error = '登录失败，请检查账号或密码';
        throw err;
      } finally {
        this.loading = false;
      }
    },
    async bootstrap() {
      if (!this.token) return;
      try {
        this.profile = await fetchProfile();
      } catch (err) {
        this.logout();
      }
    },
    logout() {
      this.token = null;
      this.profile = null;
      localStorage.removeItem('access_token');
    }
  }
});
