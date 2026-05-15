/**
 * =============================================
 *  Digital Identity Locker - Shared JavaScript
 *  Common utilities for all frontend pages
 * =============================================
 */

// ===== Authentication Helpers =====

/**
 * Check if user is authenticated (Lock File exists).
 * Returns auth data { userName, userRole } or null.
 */
async function checkAuth() {
    try {
        const response = await fetch('/api/auth/check');
        const data = await response.json();
        if (data.authenticated) {
            return {
                userName: data.userName,
                userRole: data.userRole
            };
        }
        return null;
    } catch (error) {
        return null;
    }
}

/**
 * Logout - invalidate session (destroy Lock File).
 */
async function handleLogout() {
    try {
        await fetch('/api/auth/logout', { method: 'POST' });
        showToast('info', 'Logged Out', 'Session ended successfully.');
        setTimeout(() => {
            window.location.href = '/login.html';
        }, 1000);
    } catch (error) {
        window.location.href = '/login.html';
    }
}

// ===== Toast Notification System =====

/**
 * Show a toast notification.
 * @param {string} type - 'success' | 'error' | 'warning' | 'info'
 * @param {string} title - Toast title
 * @param {string} message - Toast message
 * @param {number} duration - Auto-dismiss duration in ms (default 4000)
 */
function showToast(type, title, message, duration = 4000) {
    const container = document.getElementById('toastContainer');
    if (!container) return;

    const icons = {
        success: '✅',
        error: '❌',
        warning: '⚠️',
        info: 'ℹ️'
    };

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `
        <span class="toast-icon">${icons[type] || 'ℹ️'}</span>
        <div class="toast-content">
            <div class="toast-title">${escapeHtml(title)}</div>
            <div class="toast-message">${escapeHtml(message)}</div>
        </div>
        <button class="toast-close" onclick="this.parentElement.remove()">✕</button>
        <div class="toast-progress"></div>
    `;

    container.appendChild(toast);

    // Auto-dismiss
    setTimeout(() => {
        toast.style.animation = 'fadeInRight 0.3s ease reverse forwards';
        setTimeout(() => toast.remove(), 300);
    }, duration);
}

// ===== Formatting Utilities =====

/**
 * Format file size in human-readable format.
 */
function formatFileSize(bytes) {
    if (!bytes) return '0 B';
    const sizes = ['B', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(1024));
    return (bytes / Math.pow(1024, i)).toFixed(i === 0 ? 0 : 1) + ' ' + sizes[i];
}

/**
 * Format ISO date string to readable format.
 */
function formatDate(dateStr) {
    if (!dateStr) return '—';
    try {
        const date = new Date(dateStr);
        return date.toLocaleDateString('en-IN', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    } catch {
        return dateStr;
    }
}

/**
 * Escape HTML to prevent XSS.
 */
function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}
