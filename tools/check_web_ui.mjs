// Runs only in GitHub Actions. Fixtures exercise real UI modules without a user account.
import assert from 'node:assert/strict';
import { createServer } from 'node:http';
import { readFile, mkdir } from 'node:fs/promises';
import { resolve, extname, sep } from 'node:path';
import { chromium } from 'playwright';

const root = resolve('website/public');
const fixture = `<!doctype html><html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;600;700&family=Material+Symbols+Rounded:opsz,wght,FILL,GRAD@20..48,400,0..1,0&display=block"><link rel="stylesheet" href="/app/app.css"><link rel="stylesheet" href="/app/material.css"></head><body><div id="app"></div><div id="overlay"></div><div id="toasts"></div></body></html>`;
const server = createServer(async (req, res) => {
  if (req.url === '/fixture') { res.setHeader('Content-Type', 'text/html; charset=utf-8'); res.end(fixture); return; }
  const path = resolve(root, '.' + new URL(req.url, 'http://localhost').pathname);
  if (!path.startsWith(root + sep)) { res.writeHead(403).end(); return; }
  try {
    res.setHeader('Content-Type', ({ '.js': 'text/javascript', '.css': 'text/css', '.png': 'image/png', '.svg': 'image/svg+xml' })[extname(path)] || 'application/octet-stream');
    res.end(await readFile(path));
  } catch { res.writeHead(404).end(); }
});
await new Promise(r => server.listen(0, '127.0.0.1', r));
const base = `http://127.0.0.1:${server.address().port}`;
await mkdir('web-ui-artifacts', { recursive: true });
const browser = await chromium.launch();
try {
  for (const width of [360, 600, 899, 900, 1440]) {
    for (const theme of ['light', 'dark']) {
      const page = await browser.newPage({ viewport: { width, height: 900 }, reducedMotion: 'reduce' });
      const errors = [];
      page.on('pageerror', e => errors.push(e.message));
      await page.route('**/rc/**', route => route.fulfill({ json: [] }));
      await page.goto(base + '/fixture');
      await page.evaluate(async ({ theme }) => {
        const { store } = await import('/app/js/store.js');
        const { applyTheme, settings, h, icon } = await import('/app/js/ui.js');
        const { chatListTab } = await import('/app/js/chats.js');
        settings.theme = theme; settings.seasonal = false; settings.liquidGlass = false;
        applyTheme();
        const now = Date.now();
        store.me = { id: 'me', username: 'ryzik', displayName: 'Рыжик', flux: 24, bio: 'Всегда на связи' };
        store.connected = true;
        store.loadedOnce = true;
        const names = ['Александра', 'Друзья', 'Дизайн и вдохновение', 'Избранное', 'Команда RyzikChat'];
        store.chats = names.map((title, i) => ({
          id: 'chat-' + i, type: i === 3 ? 'saved' : 'group', title, myRole: 'member',
          members: [], unread: i === 0 ? 3 : 0, pinned: i === 0, memberCount: 5,
          createdAt: now, lastMessage: { id: 'm' + i, senderId: 'other', type: 'text', content: { text: 'Привет! Давай обсудим планы на выходные.' }, createdAt: now - i * 120000 },
        }));
        const content = h('div.tab-content', null, chatListTab().el);
        const nav = h('nav.tabbar', { 'aria-label': 'Основная навигация' },
          ...[['chat', 'Чаты'], ['contacts', 'Контакты'], ['account_circle', 'Профиль'], ['settings', 'Настройки']].map(([symbol, label], i) =>
            h('button.tab' + (i === 0 ? '.on' : ''), { 'aria-current': i === 0 ? 'page' : null }, icon(symbol), h('span.tl', null, label))));
        document.getElementById('app').append(h('div.layout', null,
          h('div.pane-list', null, content, h('div.tabbar-wrap', null, nav)),
          h('div.pane-main', null, h('div.placeholder', null, h('h2', null, 'RyzikChat'), h('p', null, 'Выберите чат, чтобы начать общение')))));
      }, { theme });
      assert.equal(await page.locator('.chat-row').count(), 5);
      assert.equal(await page.locator('.tab .tl:visible').count(), 4);
      assert.equal(await page.evaluate(() => document.documentElement.scrollWidth > innerWidth), false, `Horizontal overflow at ${width}`);
      const fab = page.getByRole('button', { name: 'Написать: новый чат, группа или канал' });
      await fab.click();
      assert.equal(await page.getByText('Новая группа', { exact: true }).isVisible(), true);
      await page.keyboard.press('Escape');
      // Verify real keyboard access to chat rows rather than relying on mouse-only handlers.
      await page.locator('.chat-row').first().focus();
      await page.keyboard.press('Enter');
      assert.equal(new URL(page.url()).hash, '#/c/chat-0');
      await page.getByRole('searchbox').fill('Несуществующий контакт');
      await page.waitForTimeout(350);
      assert.equal(await page.getByText('Ничего не найдено', { exact: true }).isVisible(), true);
      await page.getByRole('searchbox').fill('');
      await page.screenshot({ path: `web-ui-artifacts/chats-${theme}-${width}.png`, fullPage: true });
      assert.deepEqual(errors, [], `Browser errors at ${width}/${theme}`);
      if (width === 360 || width === 1440) {
        for (const [name, fn] of [['settings', 'settingsTab'], ['profile', 'profileTab'], ['contacts', 'contactsTab']]) {
          await page.evaluate(async fn => {
            const pages = await import('/app/js/pages.js');
            const container = document.querySelector('.tab-content');
            container.replaceChildren(pages[fn]().el);
          }, fn);
          await page.screenshot({ path: `web-ui-artifacts/${name}-${theme}-${width}.png`, fullPage: true });
          assert.equal(await page.evaluate(() => document.documentElement.scrollWidth > innerWidth), false);
        }
      }
      await page.close();
    }
  }
  console.log('Web UI: navigation, creation menu, keyboard, search, resize and both themes passed.');
} finally {
  await browser.close();
  await new Promise(r => server.close(r));
}
