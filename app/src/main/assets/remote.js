(() => {
  if (window.shieldRadioRemote) return;
  const el = id => document.getElementById(id);
  const open = id => { const n = el(id); return !!n && !n.hidden; };
  const wheel = () => el('wheel')?.classList.contains('open');
  const idle = () => el('now')?.classList.contains('idle') || /tune in/i.test(el('now-station')?.textContent || '');
  const key = (value, code = value) => {
    // Send the site's own documented keyboard commands, not mouse coordinates.
    for (const type of ['keydown', 'keyup']) window.dispatchEvent(new KeyboardEvent(type, {key:value, code, bubbles:true, cancelable:true}));
  };
  const focusGuide = delta => {
    const nodes = Array.from(el('guide').querySelectorAll('button, a[href]')).filter(n => n.getClientRects().length);
    if (!nodes.length) return;
    const i = nodes.indexOf(document.activeElement);
    const n = nodes[i < 0 ? (delta > 0 ? 0 : nodes.length - 1) : (i + delta + nodes.length) % nodes.length];
    n.focus(); n.scrollIntoView({block:'nearest'});
  };
  function command(action) {
    if (!el('wheel') || !el('now')) return false;
    if (open('legal')) {
      if (action === 'select') el('legal-ok')?.click();
      else if (action === 'back') return false; // Exit without accepting the notice.
      return true;
    }
    if (open('guide')) {
      if (action === 'back') key('Escape');
      else if (action === 'select') document.activeElement?.click();
      else if (['up','left','down','right'].includes(action)) focusGuide(['up','left'].includes(action) ? -1 : 1);
      return true;
    }
    if (action === 'back') { if (!wheel()) return false; key('Escape'); return true; }
    if (action === 'guide') { if (wheel()) key('Escape'); el('guide-link')?.click(); return true; }
    if (action === 'mute') { if (idle()) key(' ', 'Space'); else key('m','KeyM'); return true; }
    if (action === 'select') {
      if (wheel()) key('Enter');
      else if (idle()) key(' ', 'Space');
      else key('q','KeyQ');
      return true;
    }
    const arrows = {left:'ArrowLeft',right:'ArrowRight',up:'ArrowUp',down:'ArrowDown'};
    if (!(action in arrows)) return false;
    if (wheel()) key(arrows[action]);
    else if (action === 'up' || action === 'down') key(action === 'up' ? '[' : ']', action === 'up' ? 'BracketLeft' : 'BracketRight');
    else if (action === 'left' || action === 'right') { key('q','KeyQ'); if (wheel()) key(arrows[action]); }
    return true;
  }
  window.shieldRadioRemote = command;
  const updateHint = () => {
    const h = el('hint');
    if (h && h.textContent !== 'OK: radio wheel  •  ↑ ↓: game  •  ← →: station') h.textContent = 'OK: radio wheel  •  ↑ ↓: game  •  ← →: station';
  };
  updateHint();
  const style = document.createElement('style');
  style.textContent = '#hint { font-size: clamp(12px, 1.5vw, 23px); letter-spacing: .03em; } #guide a:focus, #guide button:focus, #legal button:focus { outline: 3px solid #fff; outline-offset: 4px; }';
  document.head.appendChild(style);
})();
