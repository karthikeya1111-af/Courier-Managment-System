// =============================================
// Auth Utilities
// =============================================

function getUser() {
  const stored = localStorage.getItem('user');
  return stored ? JSON.parse(stored) : null;
}

function persistSession(payload) {
  const userInfo = {
    userId: payload.userId,
    username: payload.username,
    email: payload.email,
    role: payload.role,
    fullName: payload.fullName,
  };
  localStorage.setItem('accessToken', payload.accessToken);
  localStorage.setItem('refreshToken', payload.refreshToken);
  localStorage.setItem('user', JSON.stringify(userInfo));
  return userInfo;
}

function clearSession() {
  localStorage.clear();
}

function requireAuth(allowedRoles = []) {
  const user = getUser();
  if (!user) {
    window.location.href = '/login.html';
    return null;
  }
  if (allowedRoles.length > 0 && !allowedRoles.includes(user.role)) {
    const roleHome = { ADMIN: '/admin/dashboard.html', CUSTOMER: '/customer/dashboard.html', AGENT: '/agent/dashboard.html' };
    window.location.href = roleHome[user.role] || '/login.html';
    return null;
  }
  return user;
}

const roleHome = {
  ADMIN: '/admin/dashboard.html',
  CUSTOMER: '/customer/dashboard.html',
  AGENT: '/agent/dashboard.html',
};

const roleProfile = {
  ADMIN: '/admin/profile.html',
  CUSTOMER: '/customer/profile.html',
  AGENT: '/agent/profile.html',
};
