import axios from 'axios';
import { usePreferenceStore } from '../store/usePreferenceStore';

export const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const customKey = usePreferenceStore.getState().apiKey;
  const apiKey = customKey || 'demo-tourism-key';
  config.headers['X-API-KEY'] = apiKey;
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    let message = 'An unexpected network error occurred';
    if (error.response) {
      if (error.response.status === 401) {
        message = 'Authentication failed: Invalid or missing X-API-KEY header.';
      } else if (error.response.data && error.response.data.error) {
        message = error.response.data.error;
      } else if (error.response.data && error.response.data.message) {
        message = error.response.data.message;
      } else {
        message = `Server returned error (${error.response.status})`;
      }
    } else if (error.request) {
      message = 'Backend server unreachable. Verify Spring Boot is running on port 8081/8082.';
    }
    return Promise.reject(new Error(message));
  }
);
