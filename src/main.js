// Sections: show one at a time. The address keeps track (#work), so links and Back work.
const sections = [...document.querySelectorAll('main section')];
const links = [...document.querySelectorAll('nav a')];

function show(move) {
  const current = sections.find(s => '#' + s.id === location.hash) || sections[0];
  for (const s of sections) s.classList.toggle('on', s === current);
  for (const a of links) {
    if (a.hash === '#' + current.id) a.setAttribute('aria-current', 'true');
    else a.removeAttribute('aria-current');
  }
  if (move) scrollTo(0, 0);
}
for (const a of links) a.addEventListener('click', event => {
  if (event.metaKey || event.ctrlKey || event.shiftKey) return;
  event.preventDefault();
  if (location.hash !== a.hash) try { history.pushState(null, '', a.hash); } catch { location.hash = a.hash; }
  show(true);
});
addEventListener('popstate', () => show(true));
addEventListener('hashchange', () => show(true));
show(false);

// Light and dark
const root = document.documentElement;
document.getElementById('theme').addEventListener('click', () => {
  root.dataset.theme = root.dataset.theme === 'dark' ? 'light' : 'dark';
  try { localStorage.setItem('theme', root.dataset.theme); } catch {}
  draw(performance.now());
});

// Background: thin lines of air that bend around the pointer, like flow around a wing.
const canvas = document.getElementById('air');
const pen = canvas.getContext('2d');
const still = matchMedia('(prefers-reduced-motion: reduce)');
const target = { x: 0, y: 0 }, body = { x: 0, y: 0 };
let width = 0, height = 0;

function size() {
  const sharp = Math.min(devicePixelRatio || 1, 2);
  width = innerWidth; height = innerHeight;
  canvas.width = width * sharp; canvas.height = height * sharp;
  pen.setTransform(sharp, 0, 0, sharp, 0, 0);
  if (!body.x) { body.x = target.x = width * .3; body.y = target.y = height * .7; }
  draw(performance.now());
}

function draw(now) {
  const t = now / 9000, reach = Math.min(170, width * .22);
  pen.clearRect(0, 0, width, height);
  pen.lineWidth = 1;
  pen.strokeStyle = `rgba(${getComputedStyle(root).getPropertyValue('--air')}, .075)`;
  for (let y0 = -20; y0 < height + 40; y0 += 46) {
    pen.beginPath();
    for (let x = 0; x <= width + 16; x += 16) {
      const wave = Math.sin(x / 310 + t + y0 / 260) * 13 + Math.sin(x / 130 - t * 1.7 + y0 / 90) * 4;
      const dx = (x - body.x) / reach, dy = (y0 - body.y) / reach;
      const push = Math.sign(dy || 1) * 62 * Math.exp(-dx * dx - Math.abs(dy) * 1.3);
      pen.lineTo(x, y0 + wave + push);
    }
    pen.stroke();
  }
}

let last = 0;
function frame(now) {
  if (still.matches) return;
  if (now - last > 30) {
    last = now;
    body.x += (target.x - body.x) * .06;
    body.y += (target.y - body.y) * .06;
    draw(now);
  }
  requestAnimationFrame(frame);
}
addEventListener('pointermove', e => { target.x = e.clientX; target.y = e.clientY; });
addEventListener('resize', size);
still.addEventListener('change', () => requestAnimationFrame(frame));
size();
requestAnimationFrame(frame);
