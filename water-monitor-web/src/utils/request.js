import axios from 'axios';
import mockAdapter from '../mock/mockAdapter';

const USE_MOCK = (import.meta.env.VITE_USE_MOCK ?? 'true') !== 'false';

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://127.0.0.1:8080',
  timeout: 15000,
  ...(USE_MOCK ? { adapter: mockAdapter } : {}),
});

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('wm_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

request.interceptors.response.use(
  (response) => {
    const payload = response.data;
    if (!payload || typeof payload !== 'object') {
      return payload;
    }

    if (payload.code === 200) {
      return payload.data;
    }

    if (payload.code === 401) {
      localStorage.removeItem('wm_token');
      localStorage.removeItem('wm_user');
      localStorage.removeItem('wm_role');
      if (!window.location.hash.includes('/login')) {
        window.location.hash = '#/login';
      }
    }

    return Promise.reject(new Error(payload.message || '请求失败'));
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('wm_token');
      localStorage.removeItem('wm_user');
      localStorage.removeItem('wm_role');
      if (!window.location.hash.includes('/login')) {
        window.location.hash = '#/login';
      }
    }

    return Promise.reject(error);
  },
);

export default request;
