// Runs before the page is drawn, so there is no flash of the wrong theme.
try { document.documentElement.dataset.theme = localStorage.getItem('theme') || 'dark'; }
catch { document.documentElement.dataset.theme = 'dark'; }
document.documentElement.classList.add('js');
