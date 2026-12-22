// Externalized boot script to allow a strict Content-Security-Policy (no 'unsafe-inline' in script-src).
(function () {
  // 1. Pre-paint dark mode mask to avoid flash of light theme
  try {
    if (localStorage.getItem('devsusana:colorMode') === 'DARK') {
      document.documentElement.setAttribute('data-theme', 'dark');
      document.documentElement.style.backgroundColor = '#111113';
      var s = document.createElement('style');
      s.id = 'pre-dark-mask';
      s.textContent = 'body{background-color:#111113!important;opacity:0;}';
      document.head.appendChild(s);
    } else {
      document.documentElement.setAttribute('data-theme', 'light');
    }
  } catch (e) {}

  // 2. Google Analytics 4 initialization
  window.dataLayer = window.dataLayer || [];
  function gtag() {
    window.dataLayer.push(arguments);
  }
  window.gtag = gtag;
  gtag('js', new Date());
  gtag('config', 'G-RWDK35L1YX');
})();
