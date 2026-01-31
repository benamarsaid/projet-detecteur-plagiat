import axios from 'axios';

// Create an axios instance with default settings
const api = axios.create({
  baseURL: 'http://localhost:8090/api',
  timeout: 30000, // 30 seconds timeout
});

// Request interceptor to add auth token if available
api.interceptors.request.use(
  (config) => {
    // Add auth token to requests if available
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle common errors
api.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    if (error.response?.status === 401) {
      // Handle unauthorized access
      localStorage.removeItem('authToken');
      localStorage.removeItem('currentUser');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;

// Specific API functions
export const authAPI = {
  register: (userData) => api.post('/auth/register', userData),
  login: (credentials) => api.post('/auth/login', credentials),
};

export const documentAPI = {
  analyzeDocument: (formData) => api.post('/analyses/analyze', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  }),
  getUserAnalyses: (userId) => api.get(`/analyses/user/${userId}`),
  getAnalysisById: (id) => api.get(`/analyses/${id}`),
};

export const generalAPI = {
  healthCheck: () => api.get('/health'),
  getInfo: () => api.get('/info'),
};