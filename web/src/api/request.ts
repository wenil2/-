import http from "./http";

export function get<T = any>(url: string, config?: any): Promise<T> {
  return http.get(url, config).then(res => res.data);
}

export function post<T = any>(url: string, data?: any, config?: any): Promise<T> {
  return http.post(url, data, config).then(res => res.data);
}

export function put<T = any>(url: string, data?: any, config?: any): Promise<T> {
  return http.put(url, data, config).then(res => res.data);
}

export function del<T = any>(url: string, config?: any): Promise<T> {
  return http.delete(url, config).then(res => res.data);
}
