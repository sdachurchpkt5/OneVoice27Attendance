// ============================================================================
// PORTAL KEHADIRAN 27 — COMPLETE MATERIAL YOU 3 RESPONSIVE ENGINE (ALL SCREENS)
// Gereja Seventh-Day Adventist PKT 5, Rancangan Sg. Manila, Sandakan
// ============================================================================

(function () {
    'use strict';

    const PATH = window.location.pathname;

    // 1. INJECT MATERIAL YOU 3 MOBILE DOCK, SHEET & AUTO-FIT TABLE STYLES
    function injectStyles() {
        if (document.getElementById('m3-engine-css')) return;
        const style = document.createElement('style');
        style.id = 'm3-engine-css';
        style.textContent = `
      /* Universal Table Auto-Fit & Single-Line "Edit / Pindah" Button */
      table th, table td {
        vertical-align: middle !important;
      }
      table th:first-child, table td:first-child {
        width: 34px !important;
        padding-left: 6px !important;
        padding-right: 4px !important;
        text-align: center !important;
      }
      table th:last-child, table td:last-child {
        width: 1% !important;
        white-space: nowrap !important;
        padding-left: 6px !important;
        padding-right: 8px !important;
        text-align: center !important;
      }
      table td:last-child button,
      table td:last-child a {
        white-space: nowrap !important;
        display: inline-flex !important;
        align-items: center !important;
        justify-content: center !important;
        padding: 5px 10px !important;
        font-size: 11.5px !important;
        line-height: 1.2 !important;
      }

      @media (max-width: 639.98px) {
        table th, table td {
          padding-left: 5px !important;
          padding-right: 5px !important;
        }
        table th {
          font-size: 10.5px !important;
          white-space: nowrap !important;
        }
        table td:nth-child(2) {
          min-width: 125px !important;
          font-size: 13px !important;
          line-height: 1.25 !important;
        }
      }

      /* Mobile Navigation Dock (< 768px) */
      @media (max-width: 767.98px) {
        header nav, .app-bar nav, .nav-links, .navbar-nav {
          display: none !important;
        }
        body {
          padding-bottom: calc(96px + env(safe-area-inset-bottom)) !important;
        }
        .m3-bottom-dock {
          position: fixed;
          bottom: 0;
          left: 0;
          right: 0;
          z-index: 9990;
          display: grid;
          grid-template-columns: repeat(5, 1fr);
          align-items: center;
          height: calc(74px + env(safe-area-inset-bottom));
          padding: 6px 4px calc(6px + env(safe-area-inset-bottom));
          background: #211F26;
          border-top: 1px solid #49454F;
          box-shadow: 0 -4px 16px rgba(0, 0, 0, 0.35);
          font-family: 'Roboto', sans-serif;
        }
        .m3-dock-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          gap: 4px;
          background: transparent;
          border: none;
          padding: 0;
          text-decoration: none;
          color: #CAC4D0;
          cursor: pointer;
          -webkit-tap-highlight-color: transparent;
        }
        .m3-dock-pill {
          width: 54px;
          height: 28px;
          border-radius: 16px;
          display: flex;
          align-items: center;
          justify-content: center;
          transition: background 0.18s ease, color 0.18s ease;
        }
        .m3-dock-pill svg {
          width: 20px;
          height: 20px;
          fill: currentColor;
        }
        .m3-dock-label {
          font-size: 11px;
          font-weight: 600;
          line-height: 1.1;
          white-space: nowrap;
        }
        .m3-dock-item.active .m3-dock-pill {
          background: #EADDFF;
          color: #21005D;
        }
        .m3-dock-item.active .m3-dock-label {
          color: #FFFFFF;
          font-weight: 700;
        }

        /* Menu Tambahan Bottom Sheet */
        .m3-sheet-backdrop {
          position: fixed;
          inset: 0;
          z-index: 9995;
          background: rgba(20, 18, 24, 0.6);
          display: flex;
          align-items: flex-end;
        }
        .m3-sheet-backdrop[hidden] {
          display: none !important;
        }
        .m3-sheet-panel {
          width: 100%;
          background: #FEF7FF;
          border-radius: 28px 28px 0 0;
          padding: 12px 18px calc(24px + env(safe-area-inset-bottom));
          box-shadow: 0 -8px 28px rgba(0, 0, 0, 0.3);
          font-family: 'Roboto', sans-serif;
        }
        .m3-sheet-handle {
          width: 36px;
          height: 4px;
          border-radius: 2px;
          background: #CAC4D0;
          margin: 0 auto 12px;
        }
        .m3-sheet-title {
          font-size: 13.5px;
          font-weight: 800;
          color: #6750A4;
          margin: 0 0 12px;
        }
        .m3-sheet-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 10px;
        }
        .m3-sheet-btn {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 12px 14px;
          border-radius: 14px;
          background: #F3EDF7;
          color: #1D1B20;
          border: 1px solid #E6E0E9;
          font-size: 13px;
          font-weight: 700;
          text-decoration: none;
          cursor: pointer;
        }
        .m3-sheet-btn.active {
          background: #EADDFF;
          color: #21005D;
          border-color: #6750A4;
        }
        .m3-sheet-btn.full-red {
          grid-column: 1 / -1;
          justify-content: center;
          background: #F9DEDC;
          color: #B3261E;
          border-color: #F2B8B5;
        }
      }

      @media (min-width: 768px) {
        .m3-bottom-dock, .m3-sheet-backdrop {
          display: none !important;
        }
      }

      @media print {
        .m3-bottom-dock, .m3-sheet-backdrop, #m3-auto-spacer {
          display: none !important;
        }
        body {
          padding-bottom: 0 !important;
        }
      }
    `;
        document.head.appendChild(style);
    }

    // 2. BUILD MATERIAL YOU 3 MOBILE BOTTOM DOCK + MENU TAMBAHAN SHEET
    function buildMobileNavigation() {
        if (PATH.includes('/login') || document.getElementById('m3BottomDock')) return;

        const isAdmin = Boolean(document.querySelector('a[href*="/admin"]'));
        const isMenuActive =
            PATH.includes('/laporan-pastor') ||
            PATH.includes('/laporan-setiausaha') ||
            PATH.includes('/admin') ||
            PATH.includes('/tukar-kata-laluan');

        const dock = document.createElement('nav');
        dock.id = 'm3BottomDock';
        dock.className = 'm3-bottom-dock';
        dock.setAttribute('aria-label', 'Navigasi Utama');

        dock.innerHTML = `
      <a href="/sekolah-sabat" class="m3-dock-item ${PATH.includes('/sekolah-sabat') ? 'active' : ''}">
        <div class="m3-dock-pill">
          <svg viewBox="0 0 24 24"><path d="M12 3L1 9l4 2.18v6L12 21l7-3.82v-6l2-1.09V17h2V9L12 3zm6.82 6L12 12.72 5.18 9 12 5.28 18.82 9zM17 15.99l-5 2.73-5-2.73v-3.72L12 15l5-2.73v3.72z"/></svg>
        </div>
        <span class="m3-dock-label">Sek. Sabat</span>
      </a>
      <a href="/pelayanan-peribadi" class="m3-dock-item ${PATH.includes('/pelayanan-peribadi') ? 'active' : ''}">
        <div class="m3-dock-pill">
          <svg viewBox="0 0 24 24"><path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/></svg>
        </div>
        <span class="m3-dock-label">Pelayanan</span>
      </a>
      <a href="/borang-a" class="m3-dock-item ${PATH.includes('/borang-a') ? 'active' : ''}">
        <div class="m3-dock-pill">
          <svg viewBox="0 0 24 24"><path d="M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z"/></svg>
        </div>
        <span class="m3-dock-label">Borang A</span>
      </a>
      <a href="/laporan-pastor" class="m3-dock-item ${PATH.includes('/laporan-pastor') ? 'active' : ''}">
        <div class="m3-dock-pill">
          <svg viewBox="0 0 24 24"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v10zm4 0h-2v-4h2v4z"/></svg>
        </div>
        <span class="m3-dock-label">Laporan</span>
      </a>
      <button type="button" id="m3MenuTrigger" class="m3-dock-item ${isMenuActive ? 'active' : ''}">
        <div class="m3-dock-pill">
          <svg viewBox="0 0 24 24"><path d="M4 8h4V4H4v4zm6 12h4v-4h-4v4zm-6 0h4v-4H4v4zm0-6h4v-4H4v4zm6 0h4v-4h-4v4zm6-10v4h4V4h-4zm-6 4h4V4h-4v4zm6 6h4v-4h-4v4zm0 6h4v-4h-4v4z"/></svg>
        </div>
        <span class="m3-dock-label">Menu</span>
      </button>
    `;

        const sheet = document.createElement('div');
        sheet.id = 'm3MenuSheet';
        sheet.className = 'm3-sheet-backdrop';
        sheet.setAttribute('hidden', '');

        const excelLink = document.querySelector('a[href*="excel"], a[href*="xls"]');
        const excelHref = excelLink ? excelLink.getAttribute('href') : '/laporan-setiausaha';

        sheet.innerHTML = `
      <div class="m3-sheet-panel" role="dialog" aria-modal="true">
        <div class="m3-sheet-handle"></div>
        <div class="m3-sheet-title">Portal Kehadiran 27 — Menu Tambahan</div>
        <div class="m3-sheet-grid">
          <a href="/laporan-pastor" class="m3-sheet-btn ${PATH.includes('/laporan-pastor') ? 'active' : ''}">📋 Laporan Pastor</a>
          <a href="/laporan-setiausaha" class="m3-sheet-btn ${PATH.includes('/laporan-setiausaha') ? 'active' : ''}">📊 Lap. Setiausaha</a>
          ${isAdmin ? `<a href="/admin" class="m3-sheet-btn ${PATH.includes('/admin') ? 'active' : ''}">⚙️ Panel Admin</a>` : ''}
          <a href="/tukar-kata-laluan" class="m3-sheet-btn ${PATH.includes('/tukar-kata-laluan') ? 'active' : ''}">🔑 Kata Laluan</a>
          <a href="${excelHref}" class="m3-sheet-btn">📥 Muat Turun Excel</a>
          <button type="button" onclick="window.print()" class="m3-sheet-btn">🖨️ Cetak</button>
          <button type="button" id="m3SheetLogoutBtn" class="m3-sheet-btn full-red">Keluar</button>
        </div>
      </div>
    `;

        document.body.appendChild(dock);
        document.body.appendChild(sheet);

        const trigger = document.getElementById('m3MenuTrigger');
        trigger.addEventListener('click', () => {
            sheet.toggleAttribute('hidden');
        });

        sheet.addEventListener('click', (e) => {
            if (e.target === sheet) {
                sheet.setAttribute('hidden', '');
            }
        });

        const logoutBtn = document.getElementById('m3SheetLogoutBtn');
        logoutBtn.addEventListener('click', () => {
            const logoutForm = document.querySelector('form[action*="logout"]');
            if (logoutForm) {
                logoutForm.submit();
            } else {
                window.location.href = '/logout';
            }
        });
    }

    // 3. UNIFIED OFFICIAL SDA LOGO (TOP NAVBAR ONLY — EXCLUDES BOTTOM DOCK ICONS)
    function applyTopNavbarLogo() {
        const headers = document.querySelectorAll('header, .app-bar, .navbar, .topbar');
        headers.forEach((header) => {
            header.querySelectorAll('svg').forEach((svg) => {
                if (svg.closest('button') || svg.closest('a') || svg.closest('.m3-bottom-dock')) return;
                const box = svg.parentElement;
                if (box && !box.querySelector('img')) {
                    box.style.setProperty('width', '44px', 'important');
                    box.style.setProperty('height', '44px', 'important');
                    box.style.setProperty('min-width', '44px', 'important');
                    box.style.setProperty('border-radius', '12px', 'important');
                    box.style.setProperty('background-color', '#EADDFF', 'important');
                    box.style.setProperty('display', 'flex', 'important');
                    box.style.setProperty('align-items', 'center', 'important');
                    box.style.setProperty('justify-content', 'center', 'important');
                    box.style.setProperty('padding', '4px', 'important');
                    box.style.setProperty('overflow', 'hidden', 'important');
                    box.innerHTML =
                        '<img src="/images/sda-logo.png" alt="Logo SDA" style="width:36px;height:36px;border-radius:50%;object-fit:cover;display:block;">';
                }
            });
        });
    }

    // 4. AUTO-CENTER ACTIVE SABBATH PILL (S1 - S13)
    function centerActiveSabbathPill() {
        const activePill = document.querySelector('.s-pill.active, .sabat-pill.active');
        if (activePill) {
            activePill.scrollIntoView({ behavior: 'smooth', inline: 'center', block: 'nearest' });
        }
    }

    // 5. AUTO-FIT BORANG A 4-FIELD METADATA ROW + MULTI-LINE WRAPPING CHURCH PILL
    function autoFitBorangAMetadata() {
        if (!PATH.includes('borang-a')) return;

        const labelEl = Array.from(document.querySelectorAll('label, div, span, strong')).find(
            (el) => el.children.length === 0 && el.textContent.trim().startsWith('Wilayah & Daerah')
        );
        if (!labelEl) return;

        let gridWrapper = labelEl.parentElement;
        while (gridWrapper && gridWrapper !== document.body) {
            const t = gridWrapper.textContent || '';
            if (t.includes('Dilaporkan Oleh') && t.includes('Kuartal & Tahun') && t.includes('Tarikh Laporan')) {
                break;
            }
            gridWrapper = gridWrapper.parentElement;
        }

        if (gridWrapper && gridWrapper !== document.body) {
            const w = window.innerWidth || document.documentElement.clientWidth;
            const cols = w >= 1280 ? '1.85fr 1fr 0.75fr 0.75fr' : w >= 640 ? '1fr 1fr' : '1fr';

            gridWrapper.style.setProperty('display', 'grid', 'important');
            gridWrapper.style.setProperty('grid-template-columns', cols, 'important');
            gridWrapper.style.setProperty('gap', '12px', 'important');
            gridWrapper.style.setProperty('align-items', 'end', 'important');

            Array.from(gridWrapper.children).forEach((c) => {
                c.style.setProperty('grid-column', 'auto', 'important');
                c.style.setProperty('width', '100%', 'important');
                c.style.setProperty('min-width', '0', 'important');
            });

            gridWrapper.querySelectorAll('input').forEach((inp) => {
                inp.style.setProperty('width', '100%', 'important');
                inp.style.setProperty('box-sizing', 'border-box', 'important');
                inp.style.setProperty('font-size', '13.5px', 'important');
                if (inp.value && inp.value.includes('Rancangan')) {
                    const pill = document.createElement('div');
                    pill.textContent = inp.value;
                    pill.style.cssText =
                        'width:100%;box-sizing:border-box;min-height:40px;padding:8px 12px;' +
                        'border-radius:12px;border:1px solid #79747E;background:#F3EDF7;' +
                        'color:#1D1B20;font-size:13.5px;line-height:1.35;' +
                        'display:flex;align-items:center;white-space:normal;word-break:break-word;';
                    inp.replaceWith(pill);
                }
            });
        }
    }

    // 6. AUTO-DETECT BOTTOM DOCK HEIGHT & INJECT LIVE CLEARANCE SPACER
    function syncBottomDockClearance() {
        document.documentElement.style.setProperty('height', 'auto', 'important');
        document.documentElement.style.setProperty('overflow-y', 'auto', 'important');
        document.body.style.setProperty('height', 'auto', 'important');
        document.body.style.setProperty('min-height', '100vh', 'important');
        document.body.style.setProperty('overflow-y', 'auto', 'important');

        const dock = document.getElementById('m3BottomDock');
        const isDockVisible = dock && window.getComputedStyle(dock).display !== 'none' && dock.offsetHeight > 0;

        let spacer = document.getElementById('m3-auto-spacer');
        if (!spacer) {
            spacer = document.createElement('div');
            spacer.id = 'm3-auto-spacer';
            spacer.setAttribute('aria-hidden', 'true');
            spacer.style.width = '100%';
            spacer.style.clear = 'both';
            spacer.style.pointerEvents = 'none';
            document.body.appendChild(spacer);
        }
        spacer.style.height = isDockVisible ? `${dock.offsetHeight + 44}px` : '28px';
    }

    function runAll() {
        injectStyles();
        buildMobileNavigation();
        applyTopNavbarLogo();
        centerActiveSabbathPill();
        autoFitBorangAMetadata();
        syncBottomDockClearance();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', runAll);
    } else {
        runAll();
    }

    window.addEventListener('load', runAll);
    window.addEventListener('resize', () => {
        autoFitBorangAMetadata();
        syncBottomDockClearance();
    });
})();

// Preload pages on hover (PC) or touchstart (Mobile) for instant page transitions
const prefetched = new Set();
document.addEventListener('pointerover', e => {
    const link = e.target.closest('a[href]');
    if (!link || link.origin !== location.origin || prefetched.has(link.href) || link.href.includes('export-excel') || link.href.includes('logout')) return;
    prefetched.add(link.href);
    const hint = document.createElement('link');
    hint.rel = 'prefetch';
    hint.href = link.href;
    document.head.appendChild(hint);
}, { passive: true });


