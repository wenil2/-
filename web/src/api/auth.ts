import http from './http';

export interface LoginPayload {
  username: string;
  password: string;
}

export interface Profile {
  id: string;
  username: string;
  fullName: string;
  phone: string;
  role: 'EMPLOYEE' | 'ADMIN';
  avatarUrl?: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  profile: Profile;
}

export interface UpdateProfilePayload {
  fullName?: string;
  phone?: string;
  password?: string;
}

export interface RegisterUserPayload {
  username: string;
  password: string;
  fullName: string;
  phone: string;
  role: 'EMPLOYEE' | 'ADMIN';
}

export const login = async (payload: LoginPayload) => {
  const { data } = await http.post<LoginResponse>('/auth/login', payload);
  return data;
};

export const fetchProfile = async () => {
  const { data } = await http.get<Profile>('/auth/me');
  return data;
};

export const updateProfile = async (payload: UpdateProfilePayload) => {
  const { data } = await http.put<Profile>('/profile', payload);
  return data;
};

export const uploadAvatar = async (file: File) => {
  const formData = new FormData();
  formData.append('file', file);
  const { data } = await http.post<Profile>('/profile/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  });
  return data;
};

export const registerUser = async (payload: RegisterUserPayload) => {
  const { data } = await http.post<Profile>('/auth/register-admin', payload);
  return data;
};
