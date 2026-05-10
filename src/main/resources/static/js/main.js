// ============================================================
//  Forum Frontier - Core JavaScript
// ============================================================

const API = {
  BASE: '/api',

  async request(method, path, body = null) {
    const opts = {
      method,
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include'
    };
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch(this.BASE + path, opts);
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.error || 'Request failed');
    return data;
  },

  get: (path) => API.request('GET', path),
  post: (path, body) => API.request('POST', path, body),
  put: (path, body) => API.request('PUT', path, body),
  delete: (path) => API.request('DELETE', path),
};

// ── Toast Notifications ──
const Toast = {
  container: null,

  init() {
    this.container = document.getElementById('toast-container');
    if (!this.container) {
      this.container = document.createElement('div');
      this.container.id = 'toast-container';
      document.body.appendChild(this.container);
    }
  },

  show(message, type = 'info', duration = 4000) {
    if (!this.container) this.init();
    const icons = { success: '✓', error: '✕', warning: '⚠', info: 'ℹ' };
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `
      <span class="toast-icon">${icons[type] || icons.info}</span>
      <span class="toast-message">${message}</span>
      <span class="toast-close" onclick="this.parentElement.remove()">×</span>
    `;
    this.container.appendChild(toast);
    setTimeout(() => {
      toast.style.animation = 'none';
      toast.style.opacity = '0';
      toast.style.transform = 'translateX(100%)';
      toast.style.transition = 'all 0.3s ease';
      setTimeout(() => toast.remove(), 300);
    }, duration);
  },

  success: (msg) => Toast.show(msg, 'success'),
  error: (msg) => Toast.show(msg, 'error'),
  warning: (msg) => Toast.show(msg, 'warning'),
  info: (msg) => Toast.show(msg, 'info'),
};

// ── Auth State ──
const Auth = {
  user: null,

  async init() {
    try {
      this.user = await API.get('/users/me');
      this.updateUI();
      return this.user;
    } catch {
      this.user = null;
      this.redirectIfProtected();
      return null;
    }
  },

  updateUI() {
    const publicPages = ['/', '/login', '/register'];
    const isPublic = publicPages.includes(window.location.pathname);

    document.querySelectorAll('[data-auth="required"]').forEach(el => {
      el.style.display = this.user ? '' : 'none';
    });
    document.querySelectorAll('[data-auth="guest"]').forEach(el => {
      el.style.display = this.user ? 'none' : '';
    });
    document.querySelectorAll('[data-role]').forEach(el => {
      const requiredRole = el.dataset.role;
      el.style.display = (this.user && this.user.role === requiredRole) ? '' : 'none';
    });

    if (this.user) {
      const usernameEls = document.querySelectorAll('[data-user-name]');
      usernameEls.forEach(el => el.textContent = this.user.fullName || this.user.username);

      const avatarEls = document.querySelectorAll('[data-user-avatar]');
      avatarEls.forEach(el => {
        el.textContent = (this.user.fullName || this.user.username).charAt(0).toUpperCase();
      });
    }
  },

  redirectIfProtected() {
    const publicPages = ['/', '/login', '/register'];
    if (!publicPages.includes(window.location.pathname)) {
      window.location.href = '/login';
    }
  },

  async logout() {
    try {
      await API.post('/auth/logout');
    } catch {}
    window.location.href = '/login';
  },

  isAdmin() { return this.user?.role === 'ADMINISTRATOR'; },
  isEducator() { return this.user?.role === 'EDUCATOR' || this.isAdmin(); },

  async requireAuth() {
    const user = await this.init();
    if (!user) {
      window.location.href = '/login';
      return null;
    }
    return user;
  }
};

// ── Modal Manager ──
const Modal = {
  open(id) {
    const overlay = document.getElementById(id);
    if (overlay) overlay.classList.add('active');
  },
  close(id) {
    const overlay = document.getElementById(id);
    if (overlay) overlay.classList.remove('active');
  },
  closeAll() {
    document.querySelectorAll('.modal-overlay').forEach(m => m.classList.remove('active'));
  }
};

// Click outside to close modal
document.addEventListener('click', (e) => {
  if (e.target.classList.contains('modal-overlay')) {
    e.target.classList.remove('active');
  }
});

// ── Dropdown Toggle ──
document.addEventListener('click', (e) => {
  const trigger = e.target.closest('[data-dropdown]');
  if (trigger) {
    const menu = document.getElementById(trigger.dataset.dropdown);
    if (menu) menu.classList.toggle('open');
    return;
  }
  document.querySelectorAll('.dropdown-menu.open').forEach(m => m.classList.remove('open'));
});

// ── Utility Functions ──
const Utils = {
  formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    const now = new Date();
    const diff = Math.floor((now - date) / 1000);
    if (diff < 60) return 'just now';
    if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    if (diff < 604800) return `${Math.floor(diff / 86400)}d ago`;
    return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
  },

  formatNumber(n) {
    if (n >= 1000000) return (n / 1000000).toFixed(1) + 'M';
    if (n >= 1000) return (n / 1000).toFixed(1) + 'k';
    return n?.toString() || '0';
  },

  escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
  },

  getInitials(name) {
    if (!name) return '?';
    return name.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2);
  },

  getAvatarColor(username) {
    const colors = ['#6366f1', '#8b5cf6', '#ec4899', '#ef4444', '#f59e0b', '#10b981', '#3b82f6', '#06b6d4'];
    let hash = 0;
    for (let c of (username || '')) hash = c.charCodeAt(0) + ((hash << 5) - hash);
    return colors[Math.abs(hash) % colors.length];
  },

  roleBadge(role) {
    const map = {
      ADMINISTRATOR: '<span class="user-role role-ADMINISTRATOR">Admin</span>',
      EDUCATOR: '<span class="user-role role-EDUCATOR">Educator</span>',
      STUDENT: '<span class="user-role role-STUDENT">Student</span>',
    };
    return map[role] || '';
  },

  threadTypeBadge(type) {
    const map = {
      QUESTION: '<span class="badge badge-question"><i class="fas fa-question-circle"></i> Question</span>',
      ANNOUNCEMENT: '<span class="badge badge-announcement"><i class="fas fa-bullhorn"></i> Announcement</span>',
      RESOURCE: '<span class="badge badge-resource"><i class="fas fa-folder"></i> Resource</span>',
      DISCUSSION: '<span class="badge badge-discussion"><i class="fas fa-comments"></i> Discussion</span>',
    };
    return map[type] || '';
  },

  debounce(fn, delay) {
    let timer;
    return (...args) => {
      clearTimeout(timer);
      timer = setTimeout(() => fn(...args), delay);
    };
  },

  renderAvatar(user, size = '') {
    const initials = Utils.getInitials(user?.fullName || user?.username || '?');
    const color = Utils.getAvatarColor(user?.username);
    const sizeClass = size ? ` avatar-${size}` : '';
    return `<div class="avatar${sizeClass}" style="background:${color}">${initials}</div>`;
  }
};

// ── Notification Polling ──
const NotifManager = {
  interval: null,

  async fetchCount() {
    try {
      const data = await API.get('/notifications/count');
      const dot = document.getElementById('notif-dot');
      const badge = document.getElementById('notif-badge');
      if (dot) dot.style.display = data.count > 0 ? 'block' : 'none';
      if (badge) badge.textContent = data.count > 0 ? data.count : '';
    } catch {}
  },

  start() {
    this.fetchCount();
    this.interval = setInterval(() => this.fetchCount(), 30000);
  },

  stop() {
    if (this.interval) clearInterval(this.interval);
  }
};

// ── Rich Text Editor Helpers ──
const Editor = {
  wrapSelection(textarea, before, after) {
    const start = textarea.selectionStart;
    const end = textarea.selectionEnd;
    const selected = textarea.value.substring(start, end);
    const replacement = before + (selected || 'text') + after;
    textarea.value = textarea.value.substring(0, start) + replacement + textarea.value.substring(end);
    textarea.focus();
    textarea.selectionStart = start + before.length;
    textarea.selectionEnd = start + before.length + (selected || 'text').length;
    textarea.dispatchEvent(new Event('input'));
  },

  insertLine(textarea, prefix) {
    const start = textarea.selectionStart;
    const before = textarea.value.substring(0, start);
    const lineStart = before.lastIndexOf('\n') + 1;
    const lineContent = textarea.value.substring(lineStart, start);
    if (!lineContent.startsWith(prefix)) {
      textarea.value = textarea.value.substring(0, lineStart) + prefix + textarea.value.substring(lineStart);
    }
    textarea.focus();
  }
};

// ── Init on Load ──
document.addEventListener('DOMContentLoaded', () => {
  Toast.init();

  // Active nav link
  const currentPath = window.location.pathname;
  document.querySelectorAll('.nav-link').forEach(link => {
    if (link.getAttribute('href') === currentPath ||
        (link.getAttribute('href') !== '/' && currentPath.startsWith(link.getAttribute('href')))) {
      link.classList.add('active');
    }
  });
});
