// =============================================
// API Module - Replaces axiosConfig.js + services.js
// =============================================
const API_BASE_URL = 'http://localhost:8080/api';

let isRefreshing = false;
let pendingRequests = [];

function processQueue(error, token = null) {
  pendingRequests.forEach(p => {
    if (error) p.reject(error);
    else p.resolve(token);
  });
  pendingRequests = [];
}

async function apiFetch(path, options = {}) {
  const accessToken = localStorage.getItem('accessToken');
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (accessToken) headers['Authorization'] = `Bearer ${accessToken}`;

  const url = `${API_BASE_URL}${path}`;
  let response = await fetch(url, { ...options, headers });

  if (response.status === 401) {
    const isAuthRoute = path.includes('/auth/refresh') || path.includes('/auth/login');
    if (isAuthRoute) {
      localStorage.clear();
      window.location.href = '/login.html';
      throw new Error('Unauthorized');
    }

    if (isRefreshing) {
      return new Promise((resolve, reject) => {
        pendingRequests.push({ resolve, reject });
      }).then(async (newToken) => {
        headers['Authorization'] = `Bearer ${newToken}`;
        return fetch(url, { ...options, headers });
      });
    }

    isRefreshing = true;
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) {
      localStorage.clear();
      window.location.href = '/login.html';
      throw new Error('No refresh token');
    }

    try {
      const refreshResponse = await fetch(`${API_BASE_URL}/auth/refresh`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken }),
      });
      const refreshData = await refreshResponse.json();
      if (!refreshResponse.ok) throw new Error('Refresh failed');
      const newAccessToken = refreshData.data.accessToken;
      localStorage.setItem('accessToken', newAccessToken);
      localStorage.setItem('refreshToken', refreshData.data.refreshToken);
      processQueue(null, newAccessToken);
      headers['Authorization'] = `Bearer ${newAccessToken}`;
      response = await fetch(url, { ...options, headers });
    } catch (err) {
      processQueue(err, null);
      localStorage.clear();
      window.location.href = '/login.html';
      throw err;
    } finally {
      isRefreshing = false;
    }
  }

  return response;
}

async function apiCall(method, path, body = null, extraHeaders = {}) {
  const options = { method, headers: extraHeaders };
  if (body) options.body = JSON.stringify(body);
  const response = await apiFetch(path, options);
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    const err = new Error(data.message || 'Request failed');
    err.response = { data, status: response.status };
    throw err;
  }
  return data;
}

function buildQuery(params = {}) {
  const filtered = Object.fromEntries(Object.entries(params).filter(([, v]) => v !== undefined && v !== null && v !== ''));
  return new URLSearchParams(filtered).toString();
}

async function apiGet(path, params = {}) {
  const qs = buildQuery(params);
  return apiCall('GET', qs ? `${path}?${qs}` : path);
}
async function apiPost(path, body) { return apiCall('POST', path, body); }
async function apiPut(path, body) { return apiCall('PUT', path, body); }
async function apiDelete(path) { return apiCall('DELETE', path); }

// =============================================
// Auth Service
// =============================================
const authService = {
  login: (data) => apiPost('/auth/login', data),
  register: (data) => apiPost('/auth/register', data),
  logout: () => apiPost('/auth/logout'),
  checkEmail: (data) => apiPost('/auth/forgot-password/check-email', data),
  resetPassword: (data) => apiPost('/auth/forgot-password/reset', data),
};

// =============================================
// Shipping / Tracking (public)
// =============================================
const shippingService = {
  calculateCost: (data) => apiPost('/shipping/calculate', data),
};

const trackingService = {
  track: (trackingNumber) => apiGet(`/tracking/${trackingNumber}`),
};

// =============================================
// Customer Service
// =============================================
const customerService = {
  bookCourier: (data) => apiPost('/customer/couriers/book', data),
  getMyBookings: (params) => apiGet('/customer/couriers', params),
  getCourierById: (id) => apiGet(`/customer/couriers/${id}`),
  cancelBooking: (id) => apiPut(`/customer/couriers/${id}/cancel`),
  getInvoice: (id) => apiGet(`/customer/couriers/${id}/invoice`),
  getProfile: () => apiGet('/customer/profile'),
  updateProfile: (data) => apiPut('/customer/profile', data),
  getNotifications: () => apiGet('/customer/notifications'),
  markAllNotificationsRead: () => apiPut('/customer/notifications/read-all'),
};

// =============================================
// Admin Service
// =============================================
const adminService = {
  getDashboard: () => apiGet('/admin/dashboard'),
  getCustomers: (params) => apiGet('/admin/customers', params),
  deleteCustomer: (id) => apiDelete(`/admin/customers/${id}`),
  getAgents: (params) => apiGet('/admin/agents', params),
  getAvailableAgents: () => apiGet('/admin/agents/available'),
  deleteAgent: (id) => apiDelete(`/admin/agents/${id}`),
  getAllCouriers: (params) => apiGet('/admin/couriers', params),
  searchCouriers: (params) => apiGet('/admin/couriers/search', params),
  getCourierById: (id) => apiGet(`/admin/couriers/${id}`),
  assignAgent: (id, data) => apiPut(`/admin/couriers/${id}/assign`, data),
  updateStatus: (id, data) => apiPut(`/admin/couriers/${id}/status`, data),
  confirmDelivery: (id) => apiPut(`/admin/couriers/${id}/confirm-delivery`),
  editCourier: (id, data) => apiPut(`/admin/couriers/${id}/edit`, data),
  deleteCourier: (id) => apiDelete(`/admin/couriers/${id}`),
  getIssues: () => apiGet('/admin/issues'),
  resolveIssue: (id) => apiPut(`/admin/issues/${id}/resolve`),
  notifyCustomer: (id) => apiPut(`/admin/issues/${id}/notify-customer`),
  rejectIssue: (id) => apiPut(`/admin/issues/${id}/reject`),
  getMyProfile: () => apiGet('/admin/profile'),
  updateMyProfile: (data) => apiPut('/admin/profile', data),
};

// =============================================
// Agent Service
// =============================================
const agentService = {
  getMyDeliveries: (params) => apiGet('/agent/deliveries', params),
  acceptDelivery: (id) => apiPut(`/agent/deliveries/${id}/accept`),
  updateStatus: (id, data) => apiPut(`/agent/deliveries/${id}/status`, data),
  getProfile: () => apiGet('/agent/profile'),
  updateProfile: (data) => apiPut('/agent/profile', data),
  reportIssue: (data) => apiPost('/agent/issues', data),
};
