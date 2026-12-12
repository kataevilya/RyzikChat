let enabled = false;
export function setLiquidGlass(value) {
  enabled = value;
  document.documentElement.classList.toggle('glass-enabled', enabled);
}
