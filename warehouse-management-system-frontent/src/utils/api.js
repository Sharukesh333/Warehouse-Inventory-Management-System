import axios from 'axios';

export const apiListeners = new Set();
export const addApiListener = (cb) => {
  apiListeners.add(cb);
  return () => apiListeners.delete(cb);
};

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  apiListeners.forEach(cb => cb({
    type: 'request',
    method: config.method.toUpperCase(),
    url: config.url,
    data: config.data
  }));
  return config;
});

api.interceptors.response.use(
  (response) => {
    apiListeners.forEach(cb => cb({
      type: 'response',
      status: response.status,
      method: response.config.method.toUpperCase(),
      url: response.config.url
    }));
    return response;
  },
  (error) => {
    apiListeners.forEach(cb => cb({
      type: 'error',
      status: error.response?.status || 'Network Error',
      message: error.message,
      method: error.config?.method?.toUpperCase() || 'GET',
      url: error.config?.url || ''
    }));
    return Promise.reject(error);
  }
);

export default api;
