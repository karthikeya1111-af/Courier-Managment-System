// =============================================
// Navbar Component
// =============================================
function renderNavbar() {
  const user = getUser();
  const navEl = document.getElementById('navbar');
  if (!navEl) return;

  let navLinks = '';

  if (!user || user.role !== 'ADMIN') {
    navLinks += `<li class="nav-item"><a class="nav-link" href="/track.html">Track Courier</a></li>`;
  }

  if (!user) {
    navLinks += `
      <li class="nav-item"><a class="nav-link" href="/login.html">Login</a></li>
      <li class="nav-item"><a class="btn btn-light btn-sm text-primary fw-semibold px-3 ms-1" href="/register.html">Register</a></li>
    `;
  } else {
    navLinks += `<li class="nav-item"><a class="nav-link" href="${roleHome[user.role]}">Dashboard</a></li>`;

    if (user.role === 'ADMIN') {
      navLinks += `
        <li class="nav-item"><a class="nav-link" href="/admin/customers.html">Customers</a></li>
        <li class="nav-item"><a class="nav-link" href="/admin/agents.html">Delivery Persons</a></li>
        <li class="nav-item"><a class="nav-link" href="/admin/couriers.html">Couriers</a></li>
        <li class="nav-item"><a class="nav-link" href="/admin/issues.html">Issues</a></li>
        <li class="nav-item"><a class="nav-link" href="/admin/reports.html">Reports</a></li>
      `;
    }

    if (user.role === 'CUSTOMER') {
      navLinks += `<li class="nav-item"><a class="nav-link" href="/customer/notifications.html" title="Notifications"><i class="bi bi-bell"></i></a></li>`;
    }

    navLinks += `
      <li class="nav-item">
        <a class="nav-link" href="${roleProfile[user.role]}" title="My Profile">
          <i class="bi bi-person-circle me-1"></i>${user.fullName}
        </a>
      </li>
      <li class="nav-item">
        <button class="btn btn-outline-light btn-sm px-3" id="logoutBtn">Logout</button>
      </li>
    `;
  }

  navEl.innerHTML = `
    <div class="container">
      <a class="navbar-brand fw-bold" href="/index.html">
        <i class="bi bi-truck me-2"></i>CMS
      </a>
      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMenu">
        <span class="navbar-toggler-icon"></span>
      </button>
      <div class="collapse navbar-collapse" id="navMenu">
        <ul class="navbar-nav ms-auto align-items-lg-center gap-lg-2">
          ${navLinks}
        </ul>
      </div>
    </div>
  `;

  const logoutBtn = document.getElementById('logoutBtn');
  if (logoutBtn) {
    logoutBtn.addEventListener('click', async () => {
      try { await authService.logout(); } catch(e) {}
      clearSession();
      window.location.href = '/login.html';
    });
  }
}

// =============================================
// Footer Component
// =============================================
function renderFooter() {
  const footerEl = document.getElementById('footer');
  if (!footerEl) return;
  footerEl.innerHTML = `
    <div class="container text-center">
      <small class="text-muted">&copy; ${new Date().getFullYear()} CMS &mdash; Courier Management System</small>
    </div>
  `;
}

document.addEventListener('DOMContentLoaded', () => {
  renderNavbar();
  renderFooter();
});
