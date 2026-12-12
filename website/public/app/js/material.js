// Shared semantic palette: neutral reading surfaces and contrast-safe action pairs.
function rgb(color) {
  if (color.startsWith('#')) {
    const n = parseInt(color.slice(1), 16);
    return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
  }
  const [h, s, l] = color.match(/[\d.]+/g).map(Number);
  const a = s / 100 * Math.min(l / 100, 1 - l / 100);
  return [0, 8, 4].map(n => {
    const k = (n + h / 30) % 12;
    return 255 * (l / 100 - a * Math.max(-1, Math.min(k - 3, 9 - k, 1)));
  });
}
function luminance(color) {
  const linear = rgb(color).map(v => { v /= 255; return v <= .04045 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4; });
  return linear[0] * .2126 + linear[1] * .7152 + linear[2] * .0722;
}
function contrast(a, b) {
  a = luminance(a); b = luminance(b);
  return (Math.max(a, b) + .05) / (Math.min(a, b) + .05);
}
export function materialPalette(palette, dark) {
  const p = { ...palette, ...(dark ? {
    bg: '#141316', surface: '#141316', 'on-surface': '#e8e1e0', 'on-surface-variant': '#cac2be',
    'sc-lowest': '#0f0e11', 'sc-low': '#1c1b1e', sc: '#222124', 'sc-high': '#2c2a2e', 'sc-highest': '#373438',
    outline: '#958c87', 'outline-variant': '#49434a',
  } : {
    bg: '#fcf9f7', surface: '#fcf9f7', 'on-surface': '#211a17', 'on-surface-variant': '#514740',
    'sc-lowest': '#ffffff', 'sc-low': '#f6f1ee', sc: '#f0ebe7', 'sc-high': '#eae4e0', 'sc-highest': '#e4ddd8',
    outline: '#7e736c', 'outline-variant': '#d5ccc5',
  }) };
  const accent = rgb(p.primary).map(v => Math.round(dark ? v + (255 - v) * .08 : v * .78));
  p.primary = '#' + accent.map(v => v.toString(16).padStart(2, '0')).join('');
  for (const role of ['primary', 'primary-container', 'secondary', 'secondary-container', 'tertiary', 'tertiary-container', 'error-container']) {
    const on = 'on-' + role;
    if (!p[on] || contrast(p[role], p[on]) < 4.5) p[on] = contrast(p[role], '#000000') >= contrast(p[role], '#ffffff') ? '#000000' : '#ffffff';
  }
  return p;
}
