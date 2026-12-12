import { test, before, after } from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import WebSocket from 'ws';
import { startServer } from '../src/index.js';

/** Публичный ключ должен быть ровно 32 байта в base64 — как у настоящего клиента. */
const pk = (seed = 'a') => Buffer.alloc(32, (seed.charCodeAt(0) % 250) + 1).toString('base64');

let srv, base, dir, ws;

before(async () => {
  dir = fs.mkdtempSync(path.join(os.tmpdir(), 'ryzik-feed-'));
  srv = await startServer({ port: 0, dataDir: dir });
  base = `http://127.0.0.1:${srv.port}`;
});
after(() => {
  try { ws?.close(); } catch { /* уже закрыт */ }
  srv.wss.close(); srv.server.closeAllConnections(); srv.server.close();
  // Windows не даёт удалить открытую базу — на Linux удаляется.
  try { fs.rmSync(dir, { recursive: true, force: true }); } catch { /* не критично */ }
});

async function api(method, url, body, token) {
  const res = await fetch(base + url, {
    method,
    headers: { 'content-type': 'application/json', ...(token ? { authorization: `Bearer ${token}` } : {}) },
    body: body ? JSON.stringify(body) : undefined,
  });
  return { status: res.status, body: await res.json() };
}

const reg = (username) => api('POST', '/api/auth/register', {
  username, displayName: username.toUpperCase(), password: 'x'.repeat(64), publicKey: pk(username), encryptedPrivateKey: 'enc-' + username,
});

test('лента: создание, приватность, реакции, просмотры, пагинация', async () => {
  const a = await reg('alice');
  const b = await reg('bob');
  const alice = a.body.token, bob = b.body.token;
  assert.equal((await api('GET', '/api/feed', null, bob)).body.posts.length, 0);

  // Понятные ошибки вместо 500.
  assert.equal((await api('POST', '/api/posts', { type: 'text', text: '' }, alice)).status, 400);
  assert.equal((await api('POST', '/api/posts', { type: 'photo' }, alice)).status, 400, 'фото без файла');
  assert.equal((await api('POST', '/api/posts', { type: 'poll', poll: { question: 'Что?', options: ['a'] } }, alice)).status, 400);

  // Боб слушает сокет: post.new приходит только тем, кому пост виден.
  ws = new WebSocket(`${base.replace('http', 'ws')}/ws?token=${bob}`);
  ws.on('error', () => {});
  const events = [];
  ws.on('message', (d) => events.push(JSON.parse(d)));
  await new Promise((r) => ws.on('open', r));

  const post = await api('POST', '/api/posts', { type: 'text', text: 'привет', privacy: 'all' }, alice);
  assert.equal(post.status, 201);
  const secret = await api('POST', '/api/posts', { type: 'text', text: 'только контакты', privacy: 'contacts' }, alice);
  assert.equal(secret.status, 201);
  const poll = await api('POST', '/api/posts', { type: 'poll', poll: { question: 'Который час?', options: ['День', 'Ночь'] } }, alice);
  assert.equal(poll.status, 201);
  assert.deepEqual(poll.body.poll, { question: 'Который час?', options: ['День', 'Ночь'] });
  assert.deepEqual(poll.body.pollVoteCounts, [0, 0]);
  assert.equal(poll.body.pollVote, null);
  assert.equal(post.body.comments, 0);

  await new Promise((r) => setTimeout(r, 100));
  let feed = (await api('GET', '/api/feed', null, bob)).body;
  assert.equal(feed.posts.length, 2, 'contacts-пост бобу не виден');
  assert.ok(feed.posts.some((p) => p.text === 'привет'));
  assert.ok(feed.posts.some((p) => p.poll?.question === 'Который час?'));
  const pollForBob = feed.posts.find((p) => p.id === poll.body.id);
  assert.deepEqual(pollForBob.pollVoteCounts, [0, 0]);
  assert.equal(pollForBob.pollVote, null);

  const comment = await api('POST', `/api/posts/${post.body.id}/comments`, { text: 'Отличный пост!' }, bob);
  assert.equal(comment.status, 201);
  assert.equal(comment.body.comment.text, 'Отличный пост!');
  assert.equal(comment.body.count, 1);
  assert.equal(comment.body.comment.likes, 0);
  assert.equal(comment.body.comment.isPinned, false);
  const comments = await api('GET', `/api/posts/${post.body.id}/comments`, null, alice);
  assert.equal(comments.body.count, 1);
  assert.equal(comments.body.comments[0].userId, b.body.user.id);
  assert.equal(comments.body.comments[0].user.id, b.body.user.id);

  const commentLike = await api('PUT', `/api/posts/${post.body.id}/comments/${comment.body.comment.id}/like`, { liked: true }, bob);
  assert.equal(commentLike.body.comment.liked, true);
  assert.equal(commentLike.body.comment.likes, 1);
  assert.equal((await api('PUT', `/api/posts/${post.body.id}/comments/${comment.body.comment.id}/pin`, { pinned: true }, bob)).status, 403, 'only the post owner can pin a comment');
  const pin = await api('PUT', `/api/posts/${post.body.id}/comments/${comment.body.comment.id}/pin`, { pinned: true }, alice);
  assert.equal(pin.body.comment.isPinned, true);

  const photoForm = new FormData();
  photoForm.append('mime', 'image/jpeg');
  photoForm.append('file', new Blob([Buffer.from('test-image')], { type: 'image/jpeg' }), 'comment.jpg');
  const photoUpload = await fetch(`${base}/api/files`, { method: 'POST', headers: { authorization: `Bearer ${bob}` }, body: photoForm });
  assert.equal(photoUpload.status, 201);
  const photoFile = await photoUpload.json();
  const photoComment = await api('POST', `/api/posts/${post.body.id}/comments`, { text: '', fileId: photoFile.id }, bob);
  assert.equal(photoComment.status, 201);
  assert.equal(photoComment.body.comment.fileId, photoFile.id);
  assert.equal((await fetch(`${base}/api/avatars/${photoFile.id}`)).status, 200);
  const listedComments = await api('GET', `/api/posts/${post.body.id}/comments`, null, alice);
  assert.equal(listedComments.body.count, 2);
  assert.equal(listedComments.body.comments.find((c) => c.id === comment.body.comment.id).likes, 1);
  assert.equal(listedComments.body.comments.find((c) => c.id === comment.body.comment.id).isPinned, true);
  assert.equal(listedComments.body.comments.find((c) => c.id === photoComment.body.comment.id).fileId, photoFile.id);
  assert.equal((await api('GET', '/api/feed', null, alice)).body.posts.find((p) => p.id === post.body.id).comments, 2);
  await new Promise((r) => setTimeout(r, 50));
  assert.ok(events.some((e) => e.type === 'post.comment' && e.postId === post.body.id));
  assert.equal((await api('POST', `/api/posts/${post.body.id}/comments`, { text: '   ' }, bob)).status, 400);
  assert.equal(feed.hasMore, false);
  assert.equal(events.filter((e) => e.type === 'post.new').length, 2, 'боб получил только видимые посты');

  // Контактам — пост виден.
  await api('PUT', `/api/contacts/${b.body.user.id}`, null, alice);
  feed = (await api('GET', '/api/feed', null, bob)).body;
  assert.equal(feed.posts.length, 3);

  // A poll stores one current choice per user and sends updated counts to viewers.
  assert.equal((await api('POST', `/api/posts/${post.body.id}/vote`, { optionIndex: 0 }, bob)).status, 400, 'regular posts are not polls');
  assert.equal((await api('POST', `/api/posts/${poll.body.id}/vote`, { optionIndex: 2 }, bob)).status, 400, 'out-of-range option');
  assert.equal((await api('POST', `/api/posts/${poll.body.id}/vote`, { optionIndex: 0 }, bob)).status, 200);
  let voted = (await api('GET', '/api/feed', null, bob)).body.posts.find((p) => p.id === poll.body.id);
  assert.deepEqual(voted.pollVoteCounts, [1, 0]);
  assert.equal(voted.pollVote, 0);
  assert.equal((await api('POST', `/api/posts/${poll.body.id}/vote`, { optionIndex: 0 }, bob)).status, 200, 'repeated votes update the existing choice');
  assert.equal((await api('POST', `/api/posts/${poll.body.id}/vote`, { optionIndex: 1 }, alice)).status, 200);
  voted = (await api('GET', '/api/feed', null, bob)).body.posts.find((p) => p.id === poll.body.id);
  assert.deepEqual(voted.pollVoteCounts, [1, 1]);
  assert.equal(voted.pollVote, 0, 'another person voting does not replace my selection');
  const pollForAlice = (await api('GET', '/api/feed', null, alice)).body.posts.find((p) => p.id === poll.body.id);
  assert.deepEqual(pollForAlice.pollVoteCounts, [1, 1]);
  assert.equal(pollForAlice.pollVote, 1);
  assert.equal((await api('POST', `/api/posts/${poll.body.id}/unvote`, {}, alice)).body.pollVote, null);
  assert.deepEqual((await api('GET', '/api/feed', null, bob)).body.posts.find((p) => p.id === poll.body.id).pollVoteCounts, [1, 0]);
  const privatePoll = await api('POST', '/api/posts', { type: 'poll', privacy: 'contacts', poll: { question: 'Secret?', options: ['yes', 'no'] } }, alice);
  const outsider = await reg('outsider');
  assert.equal((await api('POST', `/api/posts/${privatePoll.body.id}/vote`, { optionIndex: 0 }, outsider.body.token)).status, 404, 'hidden poll cannot be voted on');
  assert.equal((await api('GET', `/api/posts/${privatePoll.body.id}/comments`, null, outsider.body.token)).status, 404, 'hidden post comments stay private');

  // Реакции: своя, чужая, снятие.
  const r1 = await api('PUT', `/api/posts/${post.body.id}/reaction`, { emoji: '❤️' }, bob);
  assert.equal(r1.body.myReaction, '❤️');
  await api('PUT', `/api/posts/${post.body.id}/reaction`, { emoji: '🔥' }, alice);
  const seen = (await api('GET', '/api/feed', null, bob)).body.posts.find((p) => p.id === post.body.id);
  assert.equal(seen.reactions.length, 2);
  assert.equal(seen.reactions.find((r) => r.emoji === '❤️')?.count, 1);
  assert.equal(seen.reactions.find((r) => r.emoji === '🔥')?.count, 1);
  assert.equal(seen.myReaction, '❤️', 'чужая реакция не трогает мою');
  const r3 = await api('PUT', `/api/posts/${post.body.id}/reaction`, { emoji: null }, bob);
  assert.equal(r3.body.myReaction, null);
  assert.deepEqual(r3.body.reactions, [{ emoji: '🔥', count: 1 }]);

  // Просмотры считает сервер (повторно не считаются), список — только автору.
  await api('POST', `/api/posts/${post.body.id}/view`, null, bob);
  await api('POST', `/api/posts/${post.body.id}/view`, null, bob);
  const mine = (await api('GET', '/api/feed', null, alice)).body.posts.find((p) => p.id === post.body.id);
  assert.equal(mine.views, 1);
  const viewers = await api('GET', `/api/posts/${post.body.id}/viewers`, null, alice);
  assert.equal(viewers.body.length, 1);
  assert.equal(viewers.body[0].user.id, b.body.user.id);
  assert.equal((await api('GET', `/api/posts/${post.body.id}/viewers`, null, bob)).status, 404, 'список не автору не виден');

  // Правка и удаление — только автор.
  assert.equal((await api('PATCH', `/api/posts/${post.body.id}`, { text: 'пока' }, bob)).status, 404);
  const edited = await api('PATCH', `/api/posts/${post.body.id}`, { text: 'пока' }, alice);
  assert.equal(edited.body.text, 'пока');
  assert.ok(edited.body.editedAt);
  assert.equal((await api('DELETE', `/api/posts/${post.body.id}`, null, bob)).status, 404);
  assert.equal((await api('DELETE', `/api/posts/${post.body.id}`, null, alice)).status, 200);
  assert.equal((await api('GET', '/api/feed', null, bob)).body.posts.some((p) => p.id === post.body.id), false);

  // Пагинация: limit + before.
  for (let i = 0; i < 25; i++) await api('POST', '/api/posts', { type: 'text', text: `пост ${i}` }, alice);
  const page1 = (await api('GET', '/api/feed?limit=10', null, bob)).body;
  assert.equal(page1.posts.length, 10);
  assert.equal(page1.hasMore, true);
  const page2 = (await api('GET', `/api/feed?limit=10&before=${page1.posts[9].createdAt}`, null, bob)).body;
  assert.equal(page2.posts.length, 10);
  assert.ok(page2.posts[0].createdAt <= page1.posts[9].createdAt);
  assert.ok(page2.posts.every((p) => !page1.posts.some((q) => q.id === p.id)), 'страницы не повторяются');
});
