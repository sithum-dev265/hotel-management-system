// ============================================================
// Ocean View Resort - Main JavaScript Utilities
// ============================================================

const API_BASE = window.location.pathname.split('/').slice(0,2).join('/');

// ============ TOAST NOTIFICATIONS ============
function showToast(message, type = 'info', duration = 4000) {
  const container = document.getElementById('toastContainer') || createToastContainer();
  const icons = { success: '✅', error: '❌', warning: '⚠️', info: 'ℹ️' };
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.innerHTML = `<span>${icons[type] || 'ℹ️'}</span><span>${message}</span>`;
  container.appendChild(toast);
  setTimeout(() => {
    toast.style.animation = 'fadeOut 0.3s ease forwards';
    setTimeout(() => toast.remove(), 300);
  }, duration);
}

function createToastContainer() {
  const c = document.createElement('div');
  c.id = 'toastContainer';
  c.className = 'toast-container';
  document.body.appendChild(c);
  return c;
}

// ============ API CALLS ============
async function apiGet(url) {
  try {
    const res = await fetch(url, { credentials: 'same-origin' });
    if (res.status === 401) { window.location.href = getContextPath() + '/login.html?error=session'; return null; }
    return await res.json();
  } catch (e) {
    console.error('API GET error:', e);
    return null;
  }
}

async function apiPost(url, data) {
  try {
    const formData = new URLSearchParams(data);
    const res = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: formData,
      credentials: 'same-origin'
    });
    if (res.status === 401) { window.location.href = getContextPath() + '/login.html?error=session'; return null; }
    return await res.json();
  } catch (e) {
    console.error('API POST error:', e);
    return null;
  }
}

async function apiPut(url, data) {
  try {
    const formData = new URLSearchParams(data);
    const res = await fetch(url, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: formData,
      credentials: 'same-origin'
    });
    return await res.json();
  } catch (e) {
    console.error('API PUT error:', e);
    return null;
  }
}

// ============ SESSION MANAGEMENT ============
let currentUser = null;

async function loadSession() {
  const data = await apiGet(getContextPath() + '/api/dashboard/session');
  if (data && data.loggedIn) {
    currentUser = data;
    updateNavbar(data);
    return data;
  } else {
    window.location.href = getContextPath() + '/login.html?error=session';
    return null;
  }
}

function updateNavbar(user) {
  const nameEl = document.getElementById('navUserName');
  const roleEl = document.getElementById('navUserRole');
  if (nameEl) nameEl.textContent = user.fullName || user.username;
  if (roleEl) roleEl.textContent = user.role;
  // Hide admin links for non-admins
  if (user.role !== 'ADMIN') {
    document.querySelectorAll('.admin-only').forEach(el => el.style.display = 'none');
  }
  if (user.role === 'USER') {
    document.querySelectorAll('.staff-only').forEach(el => el.style.display = 'none');
  }
}

function getContextPath() {
  const parts = window.location.pathname.split('/');
  return '/' + parts[1];
}

// ============ FORM VALIDATION ============
function validateForm(formId) {
  const form = document.getElementById(formId);
  if (!form) return true;
  let valid = true;
  form.querySelectorAll('[required]').forEach(field => {
    clearError(field);
    if (!field.value.trim()) {
      showError(field, 'This field is required.');
      valid = false;
    }
  });
  return valid;
}

function showError(field, message) {
  field.classList.add('error');
  let errEl = field.nextElementSibling;
  if (!errEl || !errEl.classList.contains('form-error')) {
    errEl = document.createElement('div');
    errEl.className = 'form-error';
    field.parentNode.insertBefore(errEl, field.nextSibling);
  }
  errEl.innerHTML = `⚠️ ${message}`;
}

function clearError(field) {
  field.classList.remove('error');
  const errEl = field.nextElementSibling;
  if (errEl && errEl.classList.contains('form-error')) errEl.remove();
}

function clearAllErrors(formId) {
  const form = document.getElementById(formId);
  if (!form) return;
  form.querySelectorAll('.error').forEach(f => f.classList.remove('error'));
  form.querySelectorAll('.form-error').forEach(e => e.remove());
}

// ============ MODAL ============
function openModal(id) {
  const m = document.getElementById(id);
  if (m) m.classList.add('active');
}

function closeModal(id) {
  const m = document.getElementById(id);
  if (m) m.classList.remove('active');
}

// Close modal on overlay click
document.addEventListener('click', e => {
  if (e.target.classList.contains('modal-overlay')) {
    e.target.classList.remove('active');
  }
});

// ============ FORMAT HELPERS ============
function formatCurrency(amount) {
  return 'Rs. ' + parseFloat(amount).toLocaleString('en-LK', { minimumFractionDigits: 2 });
}

function formatDate(dateStr) {
  if (!dateStr) return 'N/A';
  const d = new Date(dateStr);
  return d.toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' });
}

function getStatusBadge(status) {
  const map = {
    'PENDING': 'badge-warning',
    'CONFIRMED': 'badge-primary',
    'CHECKED_IN': 'badge-success',
    'CHECKED_OUT': 'badge-secondary',
    'CANCELLED': 'badge-danger'
  };
  return `<span class="badge ${map[status] || 'badge-secondary'}">${status}</span>`;
}

function getRoomTypeBadge(type) {
  const labels = {
    'STANDARD': '🏨 Standard', 'DELUXE': '⭐ Deluxe',
    'SUITE': '👑 Suite', 'OCEAN_VIEW': '🌊 Ocean View', 'PENTHOUSE': '🏙️ Penthouse'
  };
  return labels[type] || type;
}

// ============ LOADING STATE ============
function showLoading(containerId) {
  const el = document.getElementById(containerId);
  if (el) el.innerHTML = `<div class="loading"><div class="spinner"></div><span>Loading...</span></div>`;
}

function showEmpty(containerId, message = 'No data found.') {
  const el = document.getElementById(containerId);
  if (el) el.innerHTML = `<div class="empty-state"><div class="empty-icon">📭</div><p>${message}</p></div>`;
}

// ============ LOGOUT ============
function logout() {
  if (confirm('Are you sure you want to logout?')) {
    window.location.href = getContextPath() + '/api/auth/logout';
  }
}

// ============ PRINT BILL ============
function printBill() {
  const billContent = document.getElementById('billContent');
  if (!billContent) return;
  const win = window.open('', '_blank');
  win.document.write(`
    <html><head><title>Bill - Ocean View Resort</title>
    <style>
      body { font-family: 'Courier New', monospace; padding: 20px; }
      pre { font-size: 14px; line-height: 1.8; }
    </style></head>
    <body><pre>${billContent.textContent}</pre></body></html>
  `);
  win.print();
  win.close();
}

// ============ SIDEBAR TOGGLE (Mobile) ============
function toggleSidebar() {
  document.querySelector('.sidebar')?.classList.toggle('open');
}

// Set active sidebar link
function setActiveSidebarLink() {
  const path = window.location.pathname;
  document.querySelectorAll('.sidebar-link').forEach(link => {
    if (link.getAttribute('href') && path.endsWith(link.getAttribute('href').split('/').pop())) {
      link.classList.add('active');
    }
  });
}

document.addEventListener('DOMContentLoaded', setActiveSidebarLink);
