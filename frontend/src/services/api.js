import axios from 'axios';

const API = axios.create({
  baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8080/api',
  timeout: 30000,
});

// ── Interceptors ─────────────────────────────────────────────

API.interceptors.response.use(
  (res) => res,
  (err) => {
    const msg =
      err.response?.data?.message ||
      err.response?.data?.errors?.[0] ||
      err.message ||
      'An unexpected error occurred';
    return Promise.reject(new Error(msg));
  }
);

// ── Customer API ─────────────────────────────────────────────

export const customerApi = {
  list: (params) => API.get('/customers', { params }),
  getById: (id) => API.get(`/customers/${id}`),
  create: (data) => API.post('/customers', data),
  update: (id, data) => API.put(`/customers/${id}`, data),
  delete: (id) => API.delete(`/customers/${id}`),
  bulkImport: (file) => {
    const fd = new FormData();
    fd.append('file', file);
    return API.post('/customers/bulk-import', fd, {
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 600000, // 10 min for large files
    });
  },
};

// ── Reference API ─────────────────────────────────────────────

export const referenceApi = {
  getCities: () => API.get('/reference/cities'),
};

export default API;
