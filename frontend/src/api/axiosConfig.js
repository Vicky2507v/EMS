import axios from 'axios';

const api = axios.create({
  // Vite proxies /api to the local Spring Boot server during development.
  // Set VITE_API_BASE_URL for a separately hosted frontend.
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 15000,
});

api.interceptors.response.use((response) => response, (error) => Promise.reject(error));

export function getApiError(error) {
  const data = error?.response?.data;
  if (data?.fieldErrors && Object.keys(data.fieldErrors).length) {
    return Object.values(data.fieldErrors).join(' ');
  }
  if (data?.message) return data.message;
  if (error?.response?.status === 404) return 'The requested record could not be found.';
  if (error?.response?.status >= 500) return 'The server had a problem. Please try again.';
  if (error?.response?.status === 409) return data?.message || 'This change conflicts with an existing record.';
  if (error?.response?.status === 413) return 'The selected file is too large.';
  if (error?.code === 'ECONNABORTED') return 'The request timed out. Please try again.';
  if (!error?.response) return 'Could not connect to the backend. Check the API URL and network connection.';
  return 'The request could not be completed. Please check the information and try again.';
}

export default api;
