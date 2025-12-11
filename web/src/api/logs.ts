import http from './http';

export interface WorkEntryPayload {
  locationLabel: string;
  latitude?: number;
  longitude?: number;
  project: string;
  content: string;
  startTime: string;
  endTime: string;
  progressNote?: string;
}

export interface LogPayload {
  workDate: string;
  entries: WorkEntryPayload[];
}

export const upsertLog = async (payload: LogPayload) => {
  const { data } = await http.post('/logs', payload);
  return data;
};

export const loadDailyLog = async (date: string) => {
  const { data } = await http.get('/logs/daily', { params: { date } });
  return data;
};

export const searchLogs = async (criteria: Record<string, unknown>) => {
  const { data } = await http.post('/logs/search', criteria);
  return data;
};

export const myLogs = async (params: { page?: number; size?: number }) => {
  const { data } = await http.get('/logs/mine', { params });
  return data;
};
