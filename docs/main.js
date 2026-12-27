// Phones: the menu folds away behind a button
const menu = document.getElementById('menu');
const pages = document.getElementById('pages');
function fold(shut) { pages.classList.toggle('shut', shut); menu.setAttribute('aria-expanded', !shut); }
fold(true);
menu.addEventListener('click', () => fold(!pages.classList.contains('shut')));
pages.addEventListener('click', e => { if (e.target.closest('a')) fold(true); });

// Boxes that copy their text when pressed
const said = document.getElementById('said');
for (const box of document.querySelectorAll('.copy')) {
  const text = box.querySelector('code').textContent;
  box.title = 'Copy';
  box.addEventListener('click', async () => {
    try { await navigator.clipboard.writeText(text); }
    catch { getSelection().selectAllChildren(box.querySelector('code')); return; }
    box.classList.add('done');
    said.textContent = 'Copied';
    setTimeout(() => { box.classList.remove('done'); said.textContent = ''; }, 1500);
  });
}

// Menu: darken the section being read
const headings = [...document.querySelectorAll('h2[id]')];
function mark() {
  const atEnd = scrollY > 0 && innerHeight + scrollY >= document.documentElement.scrollHeight - 2;
  const now = atEnd ? headings.at(-1) : headings.filter(h => h.getBoundingClientRect().top < 140).at(-1);
  for (const a of document.querySelectorAll('aside div a')) a.classList.toggle('now', !!now && a.hash === '#' + now.id);
}
addEventListener('scroll', mark, { passive: true });
mark();

// Search: Ctrl K or Cmd K, arrows to move, Enter to go
const box = document.getElementById('search');
const input = box.querySelector('input');
const results = box.querySelector('div');
let at = 0;

function list() {
  const words = input.value.toLowerCase().split(/\s+/).filter(Boolean);
  const hits = PAGES.filter(([page, section]) =>
    words.length ? words.every(w => (page + ' ' + section).toLowerCase().includes(w)) : !section);
  results.replaceChildren(...hits.map(([page, section, href]) => {
    const a = document.createElement('a');
    a.href = href;
    a.textContent = section ? page + ' / ' + section : page;
    a.addEventListener('click', () => box.close());
    return a;
  }));
  if (!hits.length) results.append(Object.assign(document.createElement('p'), { textContent: 'Nothing matches. Try a project name.' }));
  pick(0);
}
function pick(n) {
  const links = [...results.querySelectorAll('a')];
  at = links.length ? (n + links.length) % links.length : 0;
  links.forEach((a, i) => a.classList.toggle('on', i === at));
  links[at]?.scrollIntoView({ block: 'nearest' });
}
function open() { input.value = ''; list(); if (!box.open) box.showModal(); input.focus(); }

document.getElementById('find').addEventListener('click', open);
if (/Mac|iPhone|iPad/.test(navigator.platform)) document.querySelector('kbd').textContent = '⌘ K';
input.addEventListener('input', list);
input.addEventListener('keydown', e => {
  if (e.key === 'ArrowDown' || e.key === 'ArrowUp') { e.preventDefault(); pick(at + (e.key === 'ArrowDown' ? 1 : -1)); }
  if (e.key === 'Enter') { e.preventDefault(); results.querySelectorAll('a')[at]?.click(); }
});
box.addEventListener('click', e => { if (e.target === box) box.close(); });
addEventListener('keydown', e => {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') { e.preventDefault(); open(); }
});
