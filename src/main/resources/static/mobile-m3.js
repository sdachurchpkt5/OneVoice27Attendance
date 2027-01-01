document.addEventListener('DOMContentLoaded', function () {
    if ('serviceWorker' in navigator) {
        navigator.serviceWorker.register('/sw.js').catch(() => {});
    }

    // =========================================================================
    // 0. EDGE BACKUP D1 LIVE SYNC STATUS PILL IN TOP MASTHEAD
    // =========================================================================
    const masthead = document.querySelector('.mission-masthead');
    if (masthead && !document.getElementById('edgeBackupStatusPill')) {
        const pill = document.createElement('a');
        pill.id = 'edgeBackupStatusPill';
        pill.href = 'https://workers.dev';
        pill.target = '_blank';
        pill.rel = 'noopener';
        pill.style.cssText = 'color:#86EFAC;text-decoration:none;font-weight:800;';
        pill.textContent = '● EDGE BACKUP D1: AKTIF (AUTO-SYNC 30M) ↗';
        masthead.appendChild(pill);

        fetch('/api/sync/status')
            .then(r => r.ok ? r.json() : null)
            .then(data => {
                if (data && data.lastSync) {
                    pill.textContent = '● EDGE BACKUP D1: ' + data.lastSync + ' ↗';
                }
            })
            .catch(() => {});
    }

    // =========================================================================
    // 1. LIVE "BELUM DITANDA" (UNMARKED MEMBER) COUNTER ON SEKOLAH SABAT
    // =========================================================================
    const sumHEl = document.getElementById('sumH');
    const sumTHEl = document.getElementById('sumTH');
    const statsContainer = sumHEl ? sumHEl.closest('div').parentElement : null;

    if (sumHEl && sumTHEl && statsContainer && !document.getElementById('unmarkedChip')) {
        const chip = document.createElement('div');
        chip.id = 'unmarkedChip';
        chip.className = 'stat-chip';
        chip.style.cssText = 'background:#FEF3C7;color:#92400E;border-color:#FCD34D;';
        chip.innerHTML = '<span class="stat-lbl">BELUM DITANDA</span><span class="stat-num" id="sumUnmarked">0</span>';
        statsContainer.appendChild(chip);

        function updateUnmarkedCount() {
            const totalMembers = document.querySelectorAll('.att-seg').length;
            const h = parseInt(sumHEl.textContent, 10) || 0;
            const th = parseInt(sumTHEl.textContent, 10) || 0;
            const unmarked = Math.max(0, totalMembers - (h + th));

            const numEl = document.getElementById('sumUnmarked');
            if (numEl) numEl.textContent = String(unmarked);

            if (unmarked === 0) {
                chip.style.background = '#ECFDF5';
                chip.style.color = '#15803D';
                chip.style.borderColor = '#A7F3D0';
            } else {
                chip.style.background = '#FEF3C7';
                chip.style.color = '#92400E';
                chip.style.borderColor = '#FCD34D';
            }
        }

        updateUnmarkedCount();
        document.addEventListener('click', () => setTimeout(updateUnmarkedCount, 20));
    }

    // =========================================================================
    // 2. OFFLINE PWA QUEUE + ANTI-DOUBLE-TAP SUBMIT LOCK
    // =========================================================================
    const QUEUE_KEY = 'pkt5_offline_queue_v1';
    const getQueue = () => { try { return JSON.parse(localStorage.getItem(QUEUE_KEY) || '[]'); } catch { return []; } };
    const saveQueue = (q) => { localStorage.setItem(QUEUE_KEY, JSON.stringify(q)); renderOfflineBanner(); };

    const banner = document.createElement('div');
    banner.id = 'm3OfflineBanner';
    banner.className = 'no-print';
    banner.style.cssText = 'display:none;position:sticky;top:0;z-index:10002;padding:9px 14px;font-size:12px;font-weight:800;text-align:center;box-shadow:0 2px 10px rgba(0,0,0,0.2);';
    document.body.insertBefore(banner, document.body.firstChild);

    function showToastBanner(bg, color, text, autoHideMs = 0) {
        banner.style.background = bg;
        banner.style.color = color;
        banner.textContent = text;
        banner.style.display = 'block';
        if (autoHideMs > 0) setTimeout(renderOfflineBanner, autoHideMs);
    }

    function renderOfflineBanner() {
        const q = getQueue();
        if (!navigator.onLine) {
            banner.style.background = '#B3261E';
            banner.style.color = '#FFFFFF';
            banner.textContent = q.length > 0
                ? `📴 TIADA INTERNET — ${q.length} rekod disimpan di telefon (Auto-hantar bila talian kembali)`
                : '📴 TIADA INTERNET — Mod Luar Talian Aktif (Rekod akan disimpan di telefon dahulu)';
            banner.style.display = 'block';
        } else if (q.length > 0) {
            banner.style.background = '#FEF3C7';
            banner.style.color = '#92400E';
            banner.textContent = `🔄 Talian kembali! Menghantar ${q.length} rekod tertangguh...`;
            banner.style.display = 'block';
        } else {
            banner.style.display = 'none';
        }
    }

    async function flushOfflineQueue() {
        if (!navigator.onLine) return;
        const q = getQueue();
        if (q.length === 0) return;

        renderOfflineBanner();
        const remaining = [];
        let sentCount = 0;

        for (const item of q) {
            try {
                const liveCsrf = document.querySelector('input[name="_csrf"]')?.value;
                const params = new URLSearchParams(item.body);
                if (liveCsrf && params.has('_csrf')) params.set('_csrf', liveCsrf);

                const res = await fetch(item.action, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                    body: params.toString(),
                    credentials: 'same-origin'
                });

                if (res.ok && !res.url.includes('/login')) sentCount++;
                else remaining.push(item);
            } catch {
                remaining.push(item);
            }
        }

        saveQueue(remaining);
        if (sentCount > 0 && remaining.length === 0) {
            showToastBanner('#146C2E', '#FFFFFF', `✅ ${sentCount} rekod luar talian berjaya dihantar ke pelayan!`, 4500);
        }
    }

    document.addEventListener('submit', function (e) {
        const form = e.target;
        if (!form || form.method.toUpperCase() !== 'POST') return;
        const action = form.getAttribute('action') || window.location.pathname;
        if (action.includes('/logout') || action.includes('/login') || action.includes('/reset')) return;

        if (form.dataset.submitting === '1') {
            e.preventDefault();
            return;
        }

        const formData = new FormData(form);
        const params = new URLSearchParams();
        formData.forEach((v, k) => { if (typeof v === 'string') params.append(k, v); });
        const serialized = params.toString();

        if (!navigator.onLine) {
            e.preventDefault();
            const q = getQueue();
            const key = action + '|' + (formData.get('classId') || '') + '|' + (formData.get('quarter') || '') + '|' + (formData.get('sabbath') || '');
            const filtered = q.filter(item => item.key !== key);
            filtered.push({ key, action, body: serialized, savedAt: Date.now() });
            saveQueue(filtered);
            showToastBanner('#0F766E', '#FFFFFF', '💾 Disimpan di telefon (Offline)! Akan auto-hantar bila internet kembali.', 4000);
            return;
        }

        form.dataset.submitting = '1';
        form.querySelectorAll('button[type="submit"]').forEach(btn => {
            btn.disabled = true;
            btn.style.opacity = '0.7';
            btn.textContent = '⏳ Menyimpan...';
        });
    });

    window.addEventListener('online', () => { renderOfflineBanner(); void flushOfflineQueue(); });
    window.addEventListener('offline', renderOfflineBanner);
    renderOfflineBanner();
    if (navigator.onLine && getQueue().length > 0) void flushOfflineQueue();

    // =========================================================================
    // 3. MATERIAL YOU 3 MOBILE/TABLET BOTTOM NAV & SWIPEABLE SABBATH PILLS
    // =========================================================================
    const navbar = document.querySelector('.navbar');
    if (!navbar) return;

    if (!document.getElementById('m3-mobile-runtime-css')) {
        const styleEl = document.createElement('style');
        styleEl.id = 'm3-mobile-runtime-css';
        styleEl.textContent = `
      .m3-bottom-nav, .m3-more-sheet-backdrop, .m3-more-sheet, .m3-mobile-sabbath-strip { display: none; }
      @media (max-width: 1023.98px) {
        body { padding-bottom: 88px !important; }
        .navbar .nav-links { display: none !important; }
        .m3-mobile-sabbath-strip {
          display: flex !important; align-items: center; gap: 10px;
          background: rgba(255,255,255,0.94); padding: 10px 12px; border-radius: 16px;
          border: 1px solid #CAC4D0; margin-bottom: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.12);
        }
        .sabbath-strip-label {
          font-size: 11px; font-weight: 800; color: #6750A4; text-transform: uppercase;
          letter-spacing: 0.6px; white-space: nowrap; padding-right: 8px; border-right: 1px solid #CAC4D0;
        }
        .sabbath-pill-scroller {
          display: flex; gap: 8px; overflow-x: auto; scroll-snap-type: x mandatory;
          -webkit-overflow-scrolling: touch; scrollbar-width: none; padding: 2px; width: 100%;
        }
        .sabbath-pill-scroller::-webkit-scrollbar { display: none; }
        .sabbath-pill {
          scroll-snap-align: center; flex: 0 0 auto; display: inline-flex; flex-direction: column;
          align-items: center; justify-content: center; min-width: 56px; height: 44px; padding: 4px 12px;
          border-radius: 14px; border: 1.5px solid #CAC4D0; background: #FFFFFF; color: #49454F;
          font-size: 12.5px; font-weight: 800; cursor: pointer;
        }
        .sabbath-pill .s-date { font-size: 9.5px; font-weight: 600; opacity: 0.85; }
        .sabbath-pill.active {
          background: #EADDFF; color: #21005D; border-color: #6750A4; box-shadow: 0 2px 8px rgba(103,80,164,0.25);
        }
        .m3-bottom-nav {
          position: fixed !important; bottom: 0; left: 0; right: 0; z-index: 9999;
          display: flex !important; justify-content: space-around; align-items: center; height: 74px;
          background: #211F26; border-top: 1px solid rgba(255,255,255,0.12);
          padding: 6px 6px calc(6px + env(safe-area-inset-bottom)); box-shadow: 0 -4px 20px rgba(0,0,0,0.35);
        }
        .m3-nav-item {
          flex: 1; max-width: 110px; display: flex; flex-direction: column; align-items: center;
          justify-content: center; text-decoration: none; color: #CAC4D0; gap: 4px; padding: 4px 0;
          border: none; background: transparent; cursor: pointer;
        }
        .m3-nav-indicator {
          display: flex; align-items: center; justify-content: center; width: 56px; height: 30px; border-radius: 15px;
        }
        .m3-nav-indicator svg { width: 20px !important; height: 20px !important; display: block; }
        .m3-nav-label { font-size: 11px; font-weight: 600; white-space: nowrap; }
        .m3-nav-item.active { color: #FFFFFF; }
        .m3-nav-item.active .m3-nav-indicator { background: #EADDFF; color: #21005D; }
        .m3-nav-item.active .m3-nav-label { font-weight: 700; color: #EADDFF; }
        .m3-more-sheet-backdrop {
          position: fixed; inset: 0; background: rgba(0,0,0,0.55); z-index: 10000; backdrop-filter: blur(2px);
        }
        .m3-more-sheet-backdrop.open { display: block !important; }
        .m3-more-sheet {
          display: block !important; position: fixed; left: 0; right: 0; bottom: -100%; z-index: 10001;
          background: #FEF7FF; border-radius: 24px 24px 0 0; padding: 12px 18px calc(24px + env(safe-area-inset-bottom));
          box-shadow: 0 -8px 30px rgba(0,0,0,0.35); transition: bottom 0.28s cubic-bezier(0.2, 0, 0, 1);
        }
        .m3-more-sheet.open { bottom: 0 !important; }
        .m3-sheet-handle { width: 36px; height: 4px; background: #CAC4D0; border-radius: 99px; margin: 0 auto 12px; }
        .m3-sheet-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; }
        .m3-sheet-link {
          display: flex; align-items: center; gap: 8px; padding: 12px 14px; border-radius: 14px;
          background: #F3EDF7; color: #1D1B20; text-decoration: none; font-size: 13px; font-weight: 700;
        }
        .m3-sheet-link.active { background: #EADDFF; color: #21005D; }
      }
      @media print {
        .m3-bottom-nav, .m3-more-sheet-backdrop, .m3-more-sheet, .m3-mobile-sabbath-strip, #m3OfflineBanner { display: none !important; }
      }
    `;
        document.head.appendChild(styleEl);
    }

    const path = window.location.pathname;
    const isActive = (slugs) => slugs.some(s => path.includes(s)) ? 'active' : '';

    const sabbathSelect = document.querySelector('select[name="sabbath"], select[name="sabbathNum"], select[name="week"], select[name="minggu"], select[name="sabat"], select#sabbath, select#week, select#minggu');
    const container = document.querySelector('.wide-container');
    if (sabbathSelect && container && !document.getElementById('m3SabbathScroller')) {
        const strip = document.createElement('div');
        strip.className = 'm3-mobile-sabbath-strip no-print';
        strip.innerHTML = `<span class="sabbath-strip-label">Sabat</span><div class="sabbath-pill-scroller" id="m3SabbathScroller"></div>`;
        const scroller = strip.querySelector('#m3SabbathScroller');

        Array.from(sabbathSelect.options).forEach((opt, idx) => {
            const sNum = opt.value || String(idx + 1);
            const dateMatch = opt.textContent.match(/(\d{2}\/\d{2})/);
            const shortDate = dateMatch ? dateMatch[1] : '';

            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'sabbath-pill' + (String(sabbathSelect.value) === String(sNum) ? ' active' : '');
            btn.innerHTML = `<span>S${sNum}</span>` + (shortDate ? `<span class="s-date">${shortDate}</span>` : '');

            btn.addEventListener('click', () => {
                sabbathSelect.value = sNum;
                sabbathSelect.dispatchEvent(new Event('change', { bubbles: true }));
                if (sabbathSelect.form) sabbathSelect.form.submit();
            });
            scroller.appendChild(btn);
        });

        container.insertBefore(strip, container.firstChild);
        const activePill = scroller.querySelector('.sabbath-pill.active');
        if (activePill) activePill.scrollIntoView({ behavior: 'smooth', inline: 'center', block: 'nearest' });
    }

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

    const wrapper = document.createElement('div');
    wrapper.className = 'no-print';
    wrapper.innerHTML = `
    <nav class="m3-bottom-nav" aria-label="Navigasi Mudah Alih">
      <a href="${urlSekSabat}" class="m3-nav-item ${isActive(['sekolah-sabat'])}">
        <div class="m3-nav-indicator"><svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor"><path d="M12 3L1 9l4 2.18v6L12 21l7-3.82v-6l2-1.09V17h2V9L12 3zm6.82 6L12 12.72 5.18 9 12 5.28 18.82 9zM17 15.99l-5 2.73-5-2.73v-3.72L12 15l5-2.73v3.72z"/></svg></div>
        <span class="m3-nav-label">Sek. Sabat</span>
      </a>
      <a href="${urlPelayanan}" class="m3-nav-item ${isActive(['pelayanan-peribadi'])}">
        <div class="m3-nav-indicator"><svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor"><path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/></svg></div>
        <span class="m3-nav-label">Pelayanan</span>
      </a>
      <a href="${urlBorangA}" class="m3-nav-item ${isActive(['borang-a'])}">
        <div class="m3-nav-indicator"><svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z"/></svg></div>
        <span class="m3-nav-label">Borang A</span>
      </a>
      <a href="${urlLapSetiausaha}" class="m3-nav-item ${isActive(['laporan-setiausaha', 'laporan-pastor'])}">
        <div class="m3-nav-indicator"><svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v10zm4 0h-2v-4h2v4z"/></svg></div>
        <span class="m3-nav-label">Laporan</span>
      </a>
      <button type="button" id="m3MenuTrigger" class="m3-nav-item ${isActive(['admin', 'kata-laluan'])}">
        <div class="m3-nav-indicator"><svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor"><path d="M4 8h4V4H4v4zm6 12h4v-4h-4v4zm-6 0h4v-4H4v4zm0-6h4v-4H4v4zm6 0h4v-4h-4v4zm6-10v4h4V4h-4zm-6 4h4V4h-4v4zm6 6h4v-4h-4v4zm0 6h4v-4h-4v4z"/></svg></div>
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
// ============================================================================
// UNIFIED OFFICIAL SDA LOGO + SWIPEABLE SABBATH STRIP (ALL TEMPLATES)
// ============================================================================
(function initUnifiedBrandAndSabbath() {
    function applyUnifiedLogo() {
        document.querySelectorAll('svg').forEach((svg) => {
            const rect = svg.getBoundingClientRect();
            // Target only the top navbar emblem (within top 180px, not inside buttons)
            if (rect.top >= 0 && rect.top < 180 && !svg.closest('button')) {
                const box = svg.parentElement;
                if (box) {
                    box.classList.add('brand-logo-box');
                    box.innerHTML =
                        '<img src="/images/sda-logo.png" alt="Logo Seventh-day Adventist" ' +
                        'style="width:36px;height:36px;border-radius:50%;object-fit:cover;display:block;">';
                }
            }
        });
    }

    function centerActiveSabbathPill() {
        const activePill = document.querySelector('.s-pill.active, .sabat-pill.active');
        if (activePill) {
            activePill.scrollIntoView({ behavior: 'smooth', inline: 'center', block: 'nearest' });
        }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', () => {
            applyUnifiedLogo();
            centerActiveSabbathPill();
        });
    } else {
        applyUnifiedLogo();
        centerActiveSabbathPill();
    }
})();
