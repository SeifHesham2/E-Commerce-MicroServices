/* ============================
   ShopFlow — Frontend Logic
   ============================ */

const API_BASE = 'http://localhost:8080';

/* ===========================
   UTILS
   =========================== */
function getToken() { return localStorage.getItem('token'); }
function getUser() { return localStorage.getItem('username'); }

function setMsg(id, msg, isError = true) {
    const el = document.getElementById(id);
    if (!el) return;
    el.textContent = msg;
    el.className = (isError ? 'error-msg' : 'success-msg') + (msg ? '' : ' hidden');
}

function showToast(msg, type = 'success') {
    const t = document.getElementById('toast');
    if (!t) return;
    t.textContent = msg;
    t.className = `toast ${type}`;
    setTimeout(() => { t.className = 'toast hidden'; }, 3500);
}

function setLoading(btnId, loading) {
    const btn = document.getElementById(btnId);
    if (!btn) return;
    btn.disabled = loading;
    btn.querySelector('span').textContent = loading ? 'Please wait...' : btn.querySelector('span').dataset.original || btn.querySelector('span').textContent;
}

async function apiFetch(path, method = 'GET', body = null) {
    const opts = {
        method,
        headers: { 'Content-Type': 'application/json' },
    };
    const token = getToken();
    if (token) opts.headers['Authorization'] = `Bearer ${token}`;
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch(`${API_BASE}${path}`, opts);
    const text = await res.text();
    let data;
    try { data = JSON.parse(text); } catch { data = text; }
    if (!res.ok) throw new Error(data?.message || data || `HTTP ${res.status}`);
    return data;
}

/* ===========================
   AUTH PAGE
   =========================== */
function switchTab(tab) {
    document.getElementById('login-form').classList.toggle('hidden', tab !== 'login');
    document.getElementById('register-form').classList.toggle('hidden', tab !== 'register');
    document.getElementById('tab-login').classList.toggle('active', tab === 'login');
    document.getElementById('tab-register').classList.toggle('active', tab === 'register');
}

async function doLogin(e) {
    e.preventDefault();
    const email = document.getElementById('login-email').value;
    const password = document.getElementById('login-password').value;
    setMsg('login-error', '');
    const btn = document.getElementById('login-btn');
    btn.disabled = true;
    btn.querySelector('span').textContent = 'Signing in...';
    try {
        const data = await apiFetch('/auth/login', 'POST', { email, password });
        const token = data.token || data.accessToken || data;
        localStorage.setItem('token', token);
        // Try to extract username from JWT payload
        try {
            const payload = JSON.parse(atob(token.split('.')[1]));
            localStorage.setItem('username', payload.sub || email);
        } catch { localStorage.setItem('username', email); }
        window.location.href = 'dashboard.html';
    } catch (err) {
        setMsg('login-error', err.message || 'Login failed. Check your credentials.');
        btn.disabled = false;
        btn.querySelector('span').textContent = 'Sign In';
    }
}

async function doRegister(e) {
    e.preventDefault();
    const username = document.getElementById('reg-username').value;
    const email = document.getElementById('reg-email').value;
    const password = document.getElementById('reg-password').value;
    setMsg('reg-error', '');
    setMsg('reg-success', '');
    const btn = document.getElementById('reg-btn');
    btn.disabled = true;
    btn.querySelector('span').textContent = 'Creating...';
    try {
        await apiFetch('/auth/register', 'POST', { username, email, password });
        setMsg('reg-success', '✅ Account created! Please sign in.', false);
        document.getElementById('register-form').reset();
        setTimeout(() => switchTab('login'), 1500);
    } catch (err) {
        setMsg('reg-error', err.message || 'Registration failed.');
    } finally {
        btn.disabled = false;
        btn.querySelector('span').textContent = 'Create Account';
    }
}

/* ===========================
   DASHBOARD PAGE
   =========================== */
function requireAuth() {
    if (!getToken()) {
        window.location.href = 'index.html';
        return false;
    }
    return true;
}

function logout() {
    localStorage.clear();
    window.location.href = 'index.html';
}

function showSection(name, el) {
    document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
    document.getElementById('section-' + name).classList.add('active');
    if (el) el.classList.add('active');
    const title = { overview: 'Overview', products: 'Products', inventory: 'Inventory', orders: 'Orders' };
    document.getElementById('page-title').textContent = title[name] || name;
    if (name === 'products') loadProducts();
    if (name === 'inventory') loadInventory();
    if (name === 'orders') loadOrders();
}

function filterTable(tableId, query) {
    const q = query.toLowerCase();
    const rows = document.querySelectorAll(`#${tableId} tbody tr`);
    rows.forEach(row => {
        row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
    });
}

// ── Products ──────────────────────────────────
async function loadProducts() {
    const tbody = document.getElementById('products-tbody');
    tbody.innerHTML = '<tr><td colspan="5" class="empty-row">Loading...</td></tr>';
    try {
        const data = await apiFetch('/products');
        const list = Array.isArray(data) ? data : (data.content || data.products || []);
        document.getElementById('stat-products-count').textContent = list.length;
        tbody.innerHTML = list.length === 0
            ? '<tr><td colspan="5" class="empty-row">No products found.</td></tr>'
            : list.map(p => `
          <tr>
            <td><code style="font-size:11px;color:var(--text-muted)">${p.id ?? '—'}</code></td>
            <td><strong>${p.name ?? '—'}</strong></td>
            <td>${p.description ?? '—'}</td>
            <td style="color:var(--success)"><strong>$${(p.price ?? 0).toFixed(2)}</strong></td>
            <td><span class="badge badge-yellow">${p.category ?? '—'}</span></td>
          </tr>`).join('');
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="5" class="empty-row">⚠️ ${err.message}</td></tr>`;
    }
}

async function createProduct(e) {
    e.preventDefault();
    setMsg('p-error', '');
    try {
        await apiFetch('/products', 'POST', {
            name: document.getElementById('p-name').value,
            description: document.getElementById('p-desc').value,
            price: parseFloat(document.getElementById('p-price').value),
            category: document.getElementById('p-cat').value,
        });
        closeModal('product-modal');
        showToast('✅ Product created!');
        loadProducts();
    } catch (err) { setMsg('p-error', err.message); }
}

// ── Inventory ─────────────────────────────────
async function loadInventory() {
    const tbody = document.getElementById('inventory-tbody');
    tbody.innerHTML = '<tr><td colspan="4" class="empty-row">Loading...</td></tr>';
    try {
        const data = await apiFetch('/inventory');
        const list = Array.isArray(data) ? data : (data.content || data.items || []);
        document.getElementById('stat-inventory-count').textContent = list.length;
        tbody.innerHTML = list.length === 0
            ? '<tr><td colspan="4" class="empty-row">No inventory items found.</td></tr>'
            : list.map(i => `
          <tr>
            <td><code style="font-size:11px;color:var(--text-muted)">${i.id ?? '—'}</code></td>
            <td><code style="font-size:11px;color:var(--text-muted)">${i.productId ?? '—'}</code></td>
            <td><strong>${i.quantity ?? 0}</strong></td>
            <td>${i.warehouse ?? i.location ?? '—'}</td>
          </tr>`).join('');
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="4" class="empty-row">⚠️ ${err.message}</td></tr>`;
    }
}

async function createInventory(e) {
    e.preventDefault();
    setMsg('i-error', '');
    try {
        await apiFetch('/inventory', 'POST', {
            productId: document.getElementById('i-pid').value,
            quantity: parseInt(document.getElementById('i-qty').value),
            warehouse: document.getElementById('i-wh').value,
        });
        closeModal('inventory-modal');
        showToast('✅ Inventory item added!');
        loadInventory();
    } catch (err) { setMsg('i-error', err.message); }
}

// ── Orders ────────────────────────────────────
async function loadOrders() {
    const tbody = document.getElementById('orders-tbody');
    tbody.innerHTML = '<tr><td colspan="5" class="empty-row">Loading...</td></tr>';
    try {
        const data = await apiFetch('/orders');
        const list = Array.isArray(data) ? data : (data.content || data.orders || []);
        document.getElementById('stat-orders-count').textContent = list.length;
        tbody.innerHTML = list.length === 0
            ? '<tr><td colspan="5" class="empty-row">No orders found.</td></tr>'
            : list.map(o => {
                const statusClass = o.status === 'COMPLETED' ? 'badge-green' : o.status === 'PENDING' ? 'badge-yellow' : 'badge-red';
                return `
          <tr>
            <td><code style="font-size:11px;color:var(--text-muted)">${o.id ?? '—'}</code></td>
            <td><code style="font-size:11px;color:var(--text-muted)">${o.productId ?? '—'}</code></td>
            <td><strong>${o.quantity ?? 0}</strong></td>
            <td><span class="badge ${statusClass}">${o.status ?? '—'}</span></td>
            <td>${o.createdAt ? new Date(o.createdAt).toLocaleDateString() : '—'}</td>
          </tr>`;
            }).join('');
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="5" class="empty-row">⚠️ ${err.message}</td></tr>`;
    }
}

async function createOrder(e) {
    e.preventDefault();
    setMsg('o-error', '');
    try {
        await apiFetch('/orders', 'POST', {
            productId: document.getElementById('o-pid').value,
            quantity: parseInt(document.getElementById('o-qty').value),
        });
        closeModal('order-modal');
        showToast('✅ Order placed!');
        loadOrders();
    } catch (err) { setMsg('o-error', err.message); }
}

// ── Modals ────────────────────────────────────
function openModal(id) { document.getElementById(id).classList.remove('hidden'); }
function closeModal(id) { document.getElementById(id).classList.add('hidden'); }
function closeOnOverlay(e, id) { if (e.target === e.currentTarget) closeModal(id); }

/* ===========================
   PAGE INIT
   =========================== */
document.addEventListener('DOMContentLoaded', () => {
    // Auth page: if already logged in, redirect
    if (document.getElementById('login-form')) {
        if (getToken()) window.location.href = 'dashboard.html';
        return;
    }

    // Dashboard page
    if (document.getElementById('section-overview')) {
        if (!requireAuth()) return;
        document.getElementById('sidebar-username').textContent = getUser() || 'User';
        // Load overview stats
        Promise.allSettled([
            apiFetch('/products').then(d => {
                const l = Array.isArray(d) ? d : (d.content || d.products || []);
                document.getElementById('stat-products-count').textContent = l.length;
            }),
            apiFetch('/inventory').then(d => {
                const l = Array.isArray(d) ? d : (d.content || d.items || []);
                document.getElementById('stat-inventory-count').textContent = l.length;
            }),
            apiFetch('/orders').then(d => {
                const l = Array.isArray(d) ? d : (d.content || d.orders || []);
                document.getElementById('stat-orders-count').textContent = l.length;
            }),
        ]);
    }
});
