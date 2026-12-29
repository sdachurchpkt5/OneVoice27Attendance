document.addEventListener('DOMContentLoaded', function () {
    const navbar = document.querySelector('.navbar');
    if (!navbar) return;

    const path = window.location.pathname;
    const isActive = (slugs) => slugs.some(s => path.includes(s)) ? 'active' : '';

    // 1. Auto-inject Swipeable Sabbath Pill Strip (S1-S13)
    const sabbathSelect = document.querySelector('select[name="week"], select[name="minggu"], select[name="sabat"], select#week, select#minggu');
    const container = document.querySelector('.wide-container');
    if (sabbathSelect && container) {
        const strip = document.createElement('div');
        strip.className = 'm3-mobile-sabbath-strip no-print';
        strip.innerHTML = `<span class="sabbath-strip-label">Sabat</span><div class="sabbath-pill-scroller" id="m3SabbathScroller"></div>`;
        const scroller = strip.querySelector('#m3SabbathScroller');

        for (let s = 1; s <= 13; s++) {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'sabbath-pill' + (String(sabbathSelect.value) === String(s) ? ' active' : '');
            btn.textContent = 'S' + s;
            btn.addEventListener('click', () => {
                sabbathSelect.value = String(s);
                sabbathSelect.dispatchEvent(new Event('change', { bubbles: true }));
                if (sabbathSelect.form) sabbathSelect.form.submit();
            });
            scroller.appendChild(btn);
        }

        container.insertBefore(strip, container.firstChild);
        const activePill = scroller.querySelector('.sabbath-pill.active');
        if (activePill) activePill.scrollIntoView({ behavior: 'smooth', inline: 'center', block: 'nearest' });
    }

    // 2. Read exact URLs & CSRF logout form from your desktop .nav-links
    const desktopNav = navbar.querySelector('.nav-links');
    const findLink = (keyword, fallback) => {
        if (!desktopNav) return fallback;
        const found = Array.from(desktopNav.querySelectorAll('a')).find(a => a.getAttribute('href')?.includes(keyword));
        return found ? found.getAttribute('href') : fallback;
    };

    const urlSekSabat = findLink('sekolah-sabat', '/sekolah-sabat');
    const urlPelayanan = findLink('pelayanan-peribadi', '/pelayanan-peribadi');
    const urlBorangA = findLink('borang-a', '/borang-a');
    const urlLapSetiausaha = findLink('laporan-setiausaha', '/laporan-setiausaha');
    const urlLapPastor = findLink('laporan-pastor', '/laporan-pastor');
    const urlAdmin = findLink('admin', '/admin');
    const urlPassword = findLink('kata-laluan', '/tukar-kata-laluan');
    const excelAnchor = desktopNav ? Array.from(desktopNav.querySelectorAll('a')).find(a => a.textContent.toLowerCase().includes('excel') || a.getAttribute('href')?.includes('excel')) : null;
    const logoutForm = desktopNav ? desktopNav.querySelector('form') : null;

    // 3. Inject Material You 3 Bottom Bar + Slide-Up Menu Drawer
    const wrapper = document.createElement('div');
    wrapper.className = 'no-print';
    wrapper.innerHTML = `
    <nav class="m3-bottom-nav" aria-label="Navigasi Mudah Alih">
      <a href="${urlSekSabat}" class="m3-nav-item ${isActive(['sekolah-sabat'])}">
        <div class="m3-nav-indicator"><svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 3L1 9l4 2.18v6L12 21l7-3.82v-6l2-1.09V17h2V9L12 3zm6.82 6L12 12.72 5.18 9 12 5.28 18.82 9zM17 15.99l-5 2.73-5-2.73v-3.72L12 15l5-2.73v3.72z"/></svg></div>
        <span class="m3-nav-label">Sek. Sabat</span>
      </a>
      <a href="${urlPelayanan}" class="m3-nav-item ${isActive(['pelayanan-peribadi'])}">
        <div class="m3-nav-indicator"><svg viewBox="0 0 24 24" fill="currentColor"><path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/></svg></div>
        <span class="m3-nav-label">Pelayanan</span>
      </a>
      <a href="${urlBorangA}" class="m3-nav-item ${isActive(['borang-a'])}">
        <div class="m3-nav-indicator"><svg viewBox="0 0 24 24" fill="currentColor"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z"/></svg></div>
        <span class="m3-nav-label">Borang A</span>
      </a>
      <a href="${urlLapSetiausaha}" class="m3-nav-item ${isActive(['laporan-setiausaha', 'laporan-pastor'])}">
        <div class="m3-nav-indicator"><svg viewBox="0 0 24 24" fill="currentColor"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v10zm4 0h-2v-4h2v4z"/></svg></div>
        <span class="m3-nav-label">Laporan</span>
      </a>
      <button type="button" id="m3MenuTrigger" class="m3-nav-item ${isActive(['admin', 'kata-laluan'])}">
        <div class="m3-nav-indicator"><svg viewBox="0 0 24 24" fill="currentColor"><path d="M4 8h4V4H4v4zm6 12h4v-4h-4v4zm-6 0h4v-4H4v4zm0-6h4v-4H4v4zm6 0h4v-4h-4v4zm6-10v4h4V4h-4zm-6 4h4V4h-4v4zm6 6h4v-4h-4v4zm0 6h4v-4h-4v4z"/></svg></div>
        <span class="m3-nav-label">Menu</span>
      </button>
    </nav>

    <div id="m3MoreBackdrop" class="m3-more-sheet-backdrop"></div>
    <div id="m3MoreSheet" class="m3-more-sheet">
      <div class="m3-sheet-handle"></div>
      <div style="font-weight:800; font-size:14px; color:#6750A4; margin-bottom:12px;">Portal Kehadiran 27 — Menu Tambahan</div>
      <div class="m3-sheet-grid" id="m3SheetGrid">
        <a href="${urlLapPastor}" class="m3-sheet-link ${isActive(['laporan-pastor'])}">📋 Laporan Pastor</a>
        <a href="${urlLapSetiausaha}" class="m3-sheet-link ${isActive(['laporan-setiausaha'])}">📊 Lap. Setiausaha</a>
        ${urlAdmin ? `<a href="${urlAdmin}" class="m3-sheet-link ${isActive(['admin'])}">⚙️ Panel Admin</a>` : ''}
        <a href="${urlPassword}" class="m3-sheet-link ${isActive(['kata-laluan'])}">🔑 Kata Laluan</a>
        ${excelAnchor ? `<a href="${excelAnchor.getAttribute('href')}" class="m3-sheet-link" style="color:#0F766E;">📥 Muat Turun Excel</a>` : ''}
        <button type="button" id="m3PrintBtn" class="m3-sheet-link" style="border:none; cursor:pointer;">🖨️ Cetak</button>
      </div>
    </div>
  `;

    document.body.appendChild(wrapper);

    if (logoutForm) {
        const clonedLogout = logoutForm.cloneNode(true);
        clonedLogout.style.gridColumn = 'span 2';
        clonedLogout.style.margin = '0';
        const btn = clonedLogout.querySelector('button');
        if (btn) {
            btn.className = 'm3-sheet-link';
            btn.style.cssText = 'width:100%; border:none; color:#B3261E; justify-content:center; cursor:pointer;';
        }
        document.getElementById('m3SheetGrid').appendChild(clonedLogout);
    }

    const backdrop = document.getElementById('m3MoreBackdrop');
    const sheet = document.getElementById('m3MoreSheet');
    document.getElementById('m3MenuTrigger').addEventListener('click', () => {
        backdrop.classList.add('open');
        sheet.classList.add('open');
    });
    backdrop.addEventListener('click', () => {
        backdrop.classList.remove('open');
        sheet.classList.remove('open');
    });
    document.getElementById('m3PrintBtn').addEventListener('click', () => {
        backdrop.classList.remove('open');
        sheet.classList.remove('open');
        window.print();
    });
});
