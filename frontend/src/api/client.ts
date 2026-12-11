import axios from 'axios';

const rawApiBase = import.meta.env.VITE_API_BASE_URL?.trim();
const baseURL = rawApiBase
  ? (rawApiBase.endsWith('/api/v1') ? rawApiBase : `${rawApiBase.replace(/\/+$/, '')}/api/v1`)
  : '/api/v1';

const api = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
});

// Attach JWT token from localStorage if available
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('pharmaguard_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export default api;
