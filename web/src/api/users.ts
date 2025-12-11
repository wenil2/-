import http from './http';

export interface UserSummary {
  id: string;
  username: string;
  fullName: string;
  phone: string;
  role: 'EMPLOYEE' | 'ADMIN';
  enabled: boolean;
  avatarUrl?: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface UserQuery {
  keyword?: string;
  role?: 'EMPLOYEE' | 'ADMIN';
  enabled?: boolean;
  page?: number;
  size?: number;
}

export const fetchUsers = async (params: UserQuery = {}) => {
  const { data } = await http.get<Page<UserSummary>>('/users', { params });
  return data;
};
