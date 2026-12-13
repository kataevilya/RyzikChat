#!/usr/bin/env node
/**
 * Календарь до Нового года.
 * Без аргументов: время до 1 января следующего года.
 * Аргумент "31 декабря": показывает сколько часов (24) до Нового года.
 * Аргумент "YYYY-MM-DD": время до Нового года от этой даты.
 */
const args = process.argv.slice(2);

function startOfYear(y) {
  return new Date(y, 0, 1, 0, 0, 0, 0);
}

function nextNewYear() {
  const now = new Date();
  return startOfYear(now.getFullYear() + 1);
}

function totalHours(from, to) {
  return Math.max(0, Math.floor((to.getTime() - from.getTime()) / (3600 * 1000)));
}

function printParts(label, from, to) {
  const totalSec = Math.max(0, Math.floor((to.getTime() - from.getTime()) / 1000));
  const days = Math.floor(totalSec / 86400);
  const hours = Math.floor((totalSec % 86400) / 3600);
  const minutes = Math.floor((totalSec % 3600) / 60);
  const seconds = totalSec % 60;
  console.log(label);
  console.log(`  Дней до: ${days}`);
  console.log(`  Часов до: ${hours}`);
  console.log(`  Минут до: ${minutes}`);
  console.log(`  Секунд до: ${seconds}`);
  console.log(`  Всего часов: ${totalHours(from, to)}`);
}

function run() {
  if (args.length === 0) {
    const now = new Date();
    const target = nextNewYear();
    printParts(`До Нового года (${now.toLocaleDateString()})`, now, target);
    const y = now.getFullYear();
    const dec31 = new Date(y, 11, 31, 0, 0, 0, 0);
    console.log('31 декабря: сколько часов до Нового года');
    console.log(`  Всего часов: ${totalHours(dec31, target)}`);
  } else {
    const arg = args[0];
    let y = new Date().getFullYear();
    let m, d;
    if (arg === '31 декабря') {
      y = new Date().getFullYear();
      m = 11;
      d = 31;
    } else if (/^\d{4}-\d{2}-\d{2}$/.test(arg)) {
      const [yy, mm, dd] = arg.split('-').map(Number);
      y = yy; m = mm - 1; d = dd;
    } else {
      console.error('Исп: node newyear.js [YYYY-MM-DD | "31 декабря"]');
      process.exit(1);
    }
    const from = new Date(y, m, d, 0, 0, 0, 0);
    const to = nextNewYear();
    console.log(`${from.toLocaleDateString()}: сколько часов до Нового года`);
    console.log(`  Всего часов: ${totalHours(from, to)}`);
  }
}

run();
