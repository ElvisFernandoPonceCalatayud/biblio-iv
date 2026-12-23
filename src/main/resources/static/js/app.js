// Shared utilities for Henvi del Sur
const HENVI = {
  PEN(n) {
    const num = Number(n || 0);
    return 'S/ ' + num.toLocaleString('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  },
  qs(id) { return document.getElementById(id); },
  qsa(sel) { return Array.from(document.querySelectorAll(sel)); },
  toast(message, type = 'success') {
    const wrap = document.getElementById('toastContainer') || (() => {
      const d = document.createElement('div');
      d.id = 'toastContainer';
      d.className = 'alert-floating';
      document.body.appendChild(d);
      return d;
    })();
    const el = document.createElement('div');
    el.className = `alert alert-${type} alert-dismissible fade show`;
    el.setAttribute('role', 'alert');
    el.innerHTML = `${message}<button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>`;
    wrap.appendChild(el);
    setTimeout(() => { el.classList.remove('show'); el.remove(); }, 3500);
  },
  getCart() {
    try { return JSON.parse(localStorage.getItem('henvi_cart') || '[]'); } catch { return []; }
  },
  saveCart(cart) {
    localStorage.setItem('henvi_cart', JSON.stringify(cart));
    this.updateCartBadge();
  },
  addToCart(item) {
    const cart = this.getCart();
    const found = cart.find(x => x.id === item.id);
    if (found) {
      found.cantidad = Math.min((found.cantidad || 1) + (item.cantidad || 1), 99);
    } else {
      cart.push({ id: item.id, marca: item.marca, modelo: item.modelo, precio: Number(item.precio), imagen: item.imagen, color: item.color || '', cantidad: item.cantidad || 1, stock: item.stock || 99 });
    }
    this.saveCart(cart);
  },
  removeFromCart(id) {
    this.saveCart(this.getCart().filter(x => x.id !== id));
  },
  updateQty(id, qty) {
    const cart = this.getCart();
    const it = cart.find(x => x.id === id);
    if (!it) return;
    it.cantidad = Math.max(1, Math.min(99, Number(qty) || 1));
    this.saveCart(cart);
  },
  clearCart() { this.saveCart([]); },
  cartCount() { return this.getCart().reduce((a, b) => a + (b.cantidad || 0), 0); },
  updateCartBadge() {
    const badge = document.getElementById('cartBadge');
    if (!badge) return;
    const n = this.cartCount();
    badge.textContent = n;
    badge.style.display = n > 0 ? 'inline-block' : 'none';
  },
  async api(url, options = {}) {
    const res = await fetch(url, { headers: { 'Content-Type': 'application/json', ...(options.headers || {}) }, ...options });
    const text = await res.text();
    let data = null;
    try { data = text ? JSON.parse(text) : null; } catch { data = text; }
    if (!res.ok) {
      const msg = (data && (data.message || data.error)) || 'Error en la solicitud';
      const err = new Error(msg);
      err.status = res.status;
      err.data = data;
      throw err;
    }
    return data;
  },
  escapeHtml(s) {
    return String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  }
};

document.addEventListener('DOMContentLoaded', () => HENVI.updateCartBadge());
