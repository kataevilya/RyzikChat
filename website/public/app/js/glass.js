import '../vendor/liquid-glass.js';

const selector = '.tabbar, .topbar, .group-card, .dialog, .sheet, .menu, .composer-box, .bubble:not(.bare), .tonal-btn, .outlined-btn, .fab';
const active = new Map();
let observer, frame = 0, enabled = false;
function reconcile() {
  frame = 0;
  for (const [el, effect] of active) {
    if (!enabled || !el.isConnected || !el.matches(selector)) {
      effect.destroy(); el.classList.remove('liquid-glass'); active.delete(el);
    }
  }
  if (!enabled) return;
  for (const el of document.querySelectorAll(selector)) {
    if (active.has(el)) continue;
    const { width, height } = el.getBoundingClientRect();
    // Large sheets and nested glass use the inexpensive frosted fallback.
    if (!width || !height) continue;
    el.classList.add('liquid-glass');
    if (width > 800 || height > 800 || el.parentElement?.closest('.liquid-glass')) {
      active.set(el, { destroy() {} });
    } else {
      active.set(el, window.liquidGlass(el, { scale: -60, chroma: 4, blur: 3, fallbackBlur: 16 }));
    }
  }
}
function schedule() { if (!frame) frame = requestAnimationFrame(reconcile); }
export function setLiquidGlass(value) {
  enabled = value;
  document.documentElement.classList.toggle('glass-enabled', enabled);
  if (enabled && !observer) {
    observer = new MutationObserver(schedule);
    observer.observe(document.body, { childList: true, subtree: true });
    window.addEventListener('resize', schedule);
  } else if (!enabled && observer) {
    observer.disconnect(); observer = null;
    window.removeEventListener('resize', schedule);
  }
  schedule();
}
