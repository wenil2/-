import http from './http';

export const fetchNotifications = async () => {
  const { data } = await http.get('/notifications');
  return data;
};

export const remindEmployees = async (employeeIds: string[], message?: string) => {
  const { data } = await http.post('/notifications/remind', { employeeIds, message });
  return data;
};
