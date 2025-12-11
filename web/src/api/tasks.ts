import http from './http';

export interface TaskPayload {
  assigneeId: string;
  title: string;
  description?: string;
  dueDate?: string;
  priority?: string;
}

export interface TaskStatusPayload {
  status: string;
  progressNote?: string;
}

export const assignTask = async (payload: TaskPayload) => {
  const { data } = await http.post('/tasks', payload);
  return data;
};

export const myTasks = async () => {
  const { data } = await http.get('/tasks/my');
  return data;
};

export const updateTaskStatus = async (taskId: string, payload: TaskStatusPayload) => {
  const { data } = await http.patch(`/tasks/${taskId}`, payload);
  return data;
};
