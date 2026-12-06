// =============================================
// Toast Notification System (replaces react-toastify)
// =============================================
(function () {
  let container = null;

  function getContainer() {
    if (!container) {
      container = document.createElement('div');
      container.id = 'toast-container';
      container.style.cssText = `
        position: fixed; top: 20px; right: 20px; z-index: 99999;
        display: flex; flex-direction: column; gap: 10px; pointer-events: none;
      `;
      document.body.appendChild(container);
    }
    return container;
  }

  function showToast(message, type = 'info') {
    const c = getContainer();
    const toast = document.createElement('div');
    const colors = {
      success: '#198754', error: '#dc3545', warning: '#ffc107', info: '#0dcaf0',
    };
    const textColors = { success: '#fff', error: '#fff', warning: '#000', info: '#000' };
    const icons = { success: '✓', error: '✗', warning: '⚠', info: 'ℹ' };

    toast.style.cssText = `
      background: ${colors[type]}; color: ${textColors[type]};
      padding: 12px 20px; border-radius: 8px; box-shadow: 0 4px 20px rgba(0,0,0,0.25);
      font-size: 14px; font-weight: 500; display: flex; align-items: center; gap: 10px;
      max-width: 360px; min-width: 200px; pointer-events: all; cursor: pointer;
      animation: slideIn 0.3s ease; opacity: 1; transition: opacity 0.3s ease;
    `;
    toast.innerHTML = `<span style="font-weight:700;font-size:16px">${icons[type]}</span><span>${message}</span>`;
    toast.onclick = () => removeToast(toast);

    c.appendChild(toast);

    const style = document.createElement('style');
    style.textContent = `@keyframes slideIn { from { transform: translateX(120%); opacity:0; } to { transform: translateX(0); opacity:1; } }`;
    if (!document.getElementById('toast-style')) {
      style.id = 'toast-style';
      document.head.appendChild(style);
    }

    setTimeout(() => removeToast(toast), 4000);
  }

  function removeToast(toast) {
    toast.style.opacity = '0';
    setTimeout(() => toast.remove(), 300);
  }

  window.toast = {
    success: (msg) => showToast(msg, 'success'),
    error: (msg) => showToast(msg, 'error'),
    warn: (msg) => showToast(msg, 'warning'),
    info: (msg) => showToast(msg, 'info'),
  };
})();

// =============================================
// Utility Functions
// =============================================
function statusBadge(status) {
  const colors = {
    BOOKED: 'info', APPROVED: 'primary', PACKED: 'primary',
    OUT_FOR_DELIVERY: 'warning', AWAITING_ADMIN_CONFIRMATION: 'info',
    DELIVERED: 'success', FAILED: 'danger', CANCELLED: 'dark', ON_HOLD: 'warning',
  };
  const color = colors[status] || 'secondary';
  const label = (status || '').replaceAll('_', ' ');
  return `<span class="badge bg-${color}">${label}</span>`;
}

function spinner() {
  return `<div class="text-center py-4"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Loading...</span></div></div>`;
}

function formatDate(dateStr) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleDateString();
}

function formatDateTime(dateStr) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleString();
}

function paginationBar(page, totalPages, onPageChange) {
  if (totalPages <= 1) return '';
  let html = `<nav aria-label="Page navigation"><ul class="pagination justify-content-center mt-3">`;
  html += `<li class="page-item ${page === 0 ? 'disabled' : ''}"><button class="page-link" onclick="${onPageChange}(${page - 1})">Previous</button></li>`;
  for (let p = 0; p < totalPages; p++) {
    html += `<li class="page-item ${p === page ? 'active' : ''}"><button class="page-link" onclick="${onPageChange}(${p})">${p + 1}</button></li>`;
  }
  html += `<li class="page-item ${page === totalPages - 1 ? 'disabled' : ''}"><button class="page-link" onclick="${onPageChange}(${page + 1})">Next</button></li>`;
  html += `</ul></nav>`;
  return html;
}

// Extract error message from API error
function getErrorMessage(err, fallback = 'An error occurred') {
  if (err?.response?.data) {
    const d = err.response.data;
    if (d.data && typeof d.data === 'object') {
      Object.values(d.data).forEach(msg => toast.error(msg));
      return null;
    }
    return d.message || fallback;
  }
  return err?.message || fallback;
}
