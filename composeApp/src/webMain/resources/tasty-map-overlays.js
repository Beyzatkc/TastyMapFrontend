(function () {
    window.TastyMapOverlays = {
        PLAY_STORE_URL: 'https://play.google.com/store/apps/details?id=org.beem.tastymap',
        previewState: null,
        chipState: null,

        getWrapper: function () {
            return window.TastyMapBridge?.map?.getContainer()?.parentElement || null;
        },

        isDarkTheme: function () {
            return window.TastyMapBridge?.theme?.isDark ?? true;
        },

        detectPlatform: function () {
            const ua = navigator.userAgent || '';
            if (/Android/i.test(ua)) return 'android';
            const isIOS = /iPhone|iPad|iPod/i.test(ua) ||
                (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1);
            if (isIOS) return 'ios';
            return 'desktop';
        },

        escapeHtml: function (value) {
            return String(value ?? '')
                .replace(/&/g, '&amp;')
                .replace(/</g, '&lt;')
                .replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;')
                .replace(/'/g, '&#39;');
        },

        formatCategoryLabel: function (category) {
            const key = (category || '').trim().toLowerCase();
            if (key === 'restaurant') return 'Restoran';
            if (key === 'cafe') return 'Kafe';
            if (key === 'bakery') return 'Fırın';
            if (!key) return 'Mekan';
            return key.charAt(0).toUpperCase() + key.slice(1);
        },

        getCategoryAccent: function (category, isDark) {
            const key = (category || '').trim().toLowerCase();
            if (key === 'restaurant') return isDark ? '#82A0FF' : '#001970';
            if (key === 'cafe') return isDark ? '#FBBF24' : '#D97706';
            if (key === 'bakery') return isDark ? '#F5A623' : '#D97706';
            return isDark ? '#34D399' : '#00A86B';
        },

        setFabVisible: function (wrapper, visible) {
            const fab = wrapper?.querySelector('#tastymap-web-center-fab');
            if (!fab) return;
            fab.style.transition = 'opacity 0.18s ease';
            fab.style.opacity = visible ? '1' : '0';
            fab.style.pointerEvents = visible ? 'auto' : 'none';
        },

        // --- Ortak Yaşam Döngüsü ---

        onThemeChanged: function () {
            this.syncAll();
        },

        syncAll: function () {
            if (this.previewState) this.renderCompactPreview();
            if (this.chipState) this.renderSearchChip();
        },

        detachAll: function () {
            const wrapper = this.getWrapper();
            if (!wrapper) return;
            wrapper.querySelector('#tastymap-compact-preview')?.remove();
            wrapper.querySelector('#tastymap-search-area-chip')?.remove();
        },

        hideAll: function () {
            this.hideCompactPreview();
            this.hideSearchChip();
        },

        // --- 1. Harita Üstü "Bu Alanı Tara" Çipi ---

        updateSearchChip: function (stateName, label, onClick) {
            if (!stateName || stateName === 'HIDDEN') {
                this.hideSearchChip();
                return;
            }
            this.chipState = { stateName, label, onClick };
            this.renderSearchChip();
        },

        hideSearchChip: function () {
            this.chipState = null;
            const wrapper = this.getWrapper();
            if (!wrapper) return;
            const existing = wrapper.querySelector('#tastymap-search-area-chip');
            if (existing) existing.remove();
        },

        renderSearchChip: function () {
            if (!this.chipState) return;
            const wrapper = this.getWrapper();
            if (!wrapper) return;

            const { stateName, label, onClick } = this.chipState;
            const isDark = this.isDarkTheme();
            const isInteractive = stateName === 'ACTIONABLE';

            const bg = isDark ? '#0F172A' : '#FFFFFF';
            const textPrimary = isDark ? '#F8FAFC' : '#0F172A';
            const orange = '#FF6B4A';
            const success = isDark ? '#34D399' : '#16A34A';
            const error = isDark ? '#F87171' : '#DC2626';
            const defaultBorder = isDark ? '#334155' : '#E2E8F0';
            const shadow = isDark
                ? '0 4px 14px rgba(0, 0, 0, 0.45)'
                : '0 6px 18px rgba(15, 23, 42, 0.14)';

            const tint = stateName === 'SUCCESS' ? success
                : stateName === 'ERROR' ? error
                : orange;
            const textColor = stateName === 'SUCCESS' ? success
                : stateName === 'ERROR' ? error
                : textPrimary;
            const borderColor = stateName === 'SUCCESS' ? `${success}80`
                : stateName === 'ERROR' ? `${error}80`
                : defaultBorder;

            let iconSvg = '';
            if (stateName === 'LOADING') {
                iconSvg = `
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" style="flex-shrink:0;">
                        <circle cx="12" cy="12" r="9" stroke="${tint}" stroke-opacity="0.25" stroke-width="3"></circle>
                        <path d="M21 12a9 9 0 0 0-9-9" stroke="${tint}" stroke-width="3" stroke-linecap="round">
                            <animateTransform attributeName="transform" type="rotate" from="0 12 12" to="360 12 12" dur="0.75s" repeatCount="indefinite"/>
                        </path>
                    </svg>
                `;
            } else if (stateName === 'SUCCESS') {
                iconSvg = `
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="${tint}" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0;">
                        <polyline points="20 6 9 17 4 12"></polyline>
                    </svg>
                `;
            } else if (stateName === 'ERROR') {
                iconSvg = `
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="${tint}" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0;">
                        <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path>
                        <line x1="12" y1="9" x2="12" y2="13"></line>
                        <line x1="12" y1="17" x2="12.01" y2="17"></line>
                    </svg>
                `;
            } else {
                iconSvg = `
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="${tint}" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0;">
                        <polyline points="23 4 23 10 17 10"></polyline>
                        <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"></path>
                    </svg>
                `;
            }

            let container = wrapper.querySelector('#tastymap-search-area-chip');
            const isNew = !container;
            if (!container) {
                container = document.createElement('div');
                container.id = 'tastymap-search-area-chip';
                container.style.cssText = `
                    position: absolute;
                    top: 16px;
                    left: 50%;
                    transform: translateX(-50%);
                    z-index: 25;
                    pointer-events: none;
                `;
                wrapper.appendChild(container);
            }

            const safeLabel = this.escapeHtml(label);

            container.innerHTML = `
                <button id="tastymap-search-chip-btn" type="button" ${isInteractive ? '' : 'disabled'} style="
                    display: inline-flex;
                    align-items: center;
                    gap: 8px;
                    padding: 9px 16px;
                    border-radius: 999px;
                    border: 1px solid ${borderColor};
                    background: ${bg};
                    color: ${textColor};
                    box-shadow: ${shadow};
                    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                    font-size: 13px;
                    font-weight: 700;
                    white-space: nowrap;
                    pointer-events: auto;
                    cursor: ${isInteractive ? 'pointer' : 'default'};
                    transition: transform 0.18s ease, opacity 0.18s ease, border-color 0.2s ease;
                    ${isNew ? 'opacity: 0; transform: translateY(-8px);' : 'opacity: 1; transform: translateY(0);'}
                ">
                    ${iconSvg}
                    <span>${safeLabel}</span>
                </button>
            `;

            const btn = container.querySelector('#tastymap-search-chip-btn');
            if (!btn) return;

            if (isNew) {
                requestAnimationFrame(() => {
                    btn.style.opacity = '1';
                    btn.style.transform = 'translateY(0)';
                });
            }

            if (isInteractive) {
                btn.onmouseenter = () => { btn.style.transform = 'translateY(-1px)'; };
                btn.onmouseleave = () => { btn.style.transform = 'translateY(0)'; };
                btn.onclick = () => {
                    if (typeof onClick === 'function') onClick();
                };
            }
        },

        // --- 2. Dar Ekran / Mobil Web Önizleme Kartı ---

        showCompactPreview: function (name, category, address, lat, lng, onDismiss) {
            this.previewState = { name, category, address, lat, lng, onDismiss };
            this.renderCompactPreview();
        },

        hideCompactPreview: function () {
            this.previewState = null;
            const wrapper = this.getWrapper();
            if (!wrapper) return;
            const existing = wrapper.querySelector('#tastymap-compact-preview');
            if (existing) existing.remove();
            this.setFabVisible(wrapper, true);
        },

        renderCompactPreview: function () {
            if (!this.previewState) return;
            const wrapper = this.getWrapper();
            if (!wrapper) return;

            const { name, category, address, lat, lng, onDismiss } = this.previewState;
            const isDark = this.isDarkTheme();
            const platform = this.detectPlatform();

            const bg = isDark ? '#0F172A' : '#FFFFFF';
            const surfaceAlt = isDark ? '#1E293B' : '#F8FAFC';
            const border = isDark ? '#334155' : '#E2E8F0';
            const textPrimary = isDark ? '#F8FAFC' : '#0F172A';
            const textSecondary = isDark ? '#94A3B8' : '#475569';
            const orange = '#FF6B4A';
            const accent = this.getCategoryAccent(category, isDark);
            const shadow = isDark
                ? '0 14px 36px rgba(0, 0, 0, 0.55)'
                : '0 12px 32px rgba(15, 23, 42, 0.16)';

            const safeName = this.escapeHtml(name);
            const safeCategory = this.escapeHtml(this.formatCategoryLabel(category));
            const safeAddress = this.escapeHtml(address);
            const appleMapsUrl = `https://maps.apple.com/?daddr=${encodeURIComponent(lat)},${encodeURIComponent(lng)}&q=${encodeURIComponent(name || '')}`;

            let actionBlock = '';
            if (platform === 'android') {
                actionBlock = `
                    <div style="background:${surfaceAlt}; border:1px solid ${border}; border-radius:12px; padding:10px 12px; margin-top:12px;">
                        <div style="font-size:12px; line-height:1.45; color:${textSecondary}; margin-bottom:10px;">
                            Yorumlar, AI özeti ve canlı yol tarifini kullanmak için TastyMap Android uygulamasını indir.
                        </div>
                        <a href="${this.PLAY_STORE_URL}" target="_blank" rel="noopener noreferrer" style="
                            display:flex; align-items:center; justify-content:center; gap:8px;
                            width:100%; box-sizing:border-box; padding:10px 14px; border-radius:10px;
                            background:${orange}; color:#FFFFFF; text-decoration:none;
                            font-size:13px; font-weight:700; cursor:pointer;
                        ">
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M8 5v14l11-7z"/>
                            </svg>
                            <span>Google Play'den Ücretsiz İndir</span>
                        </a>
                    </div>
                `;
            } else if (platform === 'ios') {
                actionBlock = `
                    <div style="background:${surfaceAlt}; border:1px solid ${border}; border-radius:12px; padding:10px 12px; margin-top:12px;">
                        <div style="font-size:12px; line-height:1.45; color:${textSecondary}; margin-bottom:10px;">
                            <strong style="color:${textPrimary};">Çok yakında App Store'da!</strong>
                            Detaylı yorumlar ve AI özeti için şimdilik bilgisayardan giriş yapabilirsin.
                        </div>
                        <a href="${appleMapsUrl}" target="_blank" rel="noopener noreferrer" style="
                            display:flex; align-items:center; justify-content:center; gap:8px;
                            width:100%; box-sizing:border-box; padding:10px 14px; border-radius:10px;
                            background:${orange}; color:#FFFFFF; text-decoration:none;
                            font-size:13px; font-weight:700; cursor:pointer;
                        ">
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M21.71 11.29l-9-9a.996.996 0 00-1.41 0l-9 9a.996.996 0 000 1.41l9 9c.39.39 1.02.39 1.41 0l9-9a.996.996 0 000-1.41zM14 14.5V12h-4v3H8v-4c0-.55.45-1 1-1h5V7.5l3.5 3.5-3.5 3.5z"/>
                            </svg>
                            <span>Apple Haritalar'da Yol Tarifi</span>
                        </a>
                    </div>
                `;
            } else {
                actionBlock = `
                    <div style="
                        display:flex; align-items:flex-start; gap:10px;
                        background:${surfaceAlt}; border:1px solid ${border};
                        border-radius:12px; padding:10px 12px; margin-top:12px;
                    ">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="${orange}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0; margin-top:1px;">
                            <polyline points="15 3 21 3 21 9"></polyline>
                            <polyline points="9 21 3 21 3 15"></polyline>
                            <line x1="21" y1="3" x2="14" y2="10"></line>
                            <line x1="3" y1="21" x2="10" y2="14"></line>
                        </svg>
                        <div style="font-size:12px; line-height:1.45; color:${textSecondary};">
                            Yorumlar, AI özeti, arama ve yol tarifi panelini görmek için tarayıcı penceresini biraz genişletin.
                        </div>
                    </div>
                `;
            }

            let container = wrapper.querySelector('#tastymap-compact-preview');
            const isNew = !container;
            if (!container) {
                container = document.createElement('div');
                container.id = 'tastymap-compact-preview';
                container.style.cssText = `
                    position: absolute;
                    left: 12px;
                    right: 12px;
                    bottom: 16px;
                    z-index: 30;
                    display: flex;
                    justify-content: center;
                    pointer-events: none;
                `;
                wrapper.appendChild(container);
            }

            container.innerHTML = `
                <div id="tastymap-compact-card" style="
                    width: 100%;
                    max-width: 420px;
                    background: ${bg};
                    border: 1px solid ${border};
                    border-radius: 18px;
                    box-shadow: ${shadow};
                    padding: 14px 16px 16px 16px;
                    box-sizing: border-box;
                    pointer-events: auto;
                    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                    color: ${textPrimary};
                    transition: transform 0.22s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.2s ease;
                    ${isNew ? 'opacity: 0; transform: translateY(14px);' : 'opacity: 1; transform: translateY(0);'}
                ">
                    <div style="display:flex; justify-content:space-between; align-items:flex-start; gap:10px;">
                        <div style="min-width:0; flex:1;">
                            <span style="
                                display:inline-block;
                                font-size:11px; font-weight:700; letter-spacing:0.2px;
                                color:${accent}; background:${accent}22;
                                padding:3px 8px; border-radius:6px; margin-bottom:6px;
                            ">${safeCategory}</span>
                            <div style="
                                font-size:16px; font-weight:700; line-height:1.3;
                                color:${textPrimary};
                                display:-webkit-box; -webkit-line-clamp:2; -webkit-box-orient:vertical; overflow:hidden;
                            ">${safeName}</div>
                        </div>
                        <button id="tastymap-compact-close" type="button" aria-label="Kapat" style="
                            width:30px; height:30px; border-radius:15px; border:none;
                            background:${surfaceAlt}; color:${textSecondary};
                            font-size:18px; line-height:1; cursor:pointer; flex-shrink:0;
                            display:flex; align-items:center; justify-content:center;
                        ">&times;</button>
                    </div>

                    ${safeAddress ? `
                        <div style="display:flex; align-items:flex-start; gap:6px; margin-top:8px; color:${textSecondary}; font-size:12px; line-height:1.4;">
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="${orange}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="flex-shrink:0; margin-top:2px;">
                                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                                <circle cx="12" cy="10" r="3"></circle>
                            </svg>
                            <span style="display:-webkit-box; -webkit-line-clamp:2; -webkit-box-orient:vertical; overflow:hidden;">${safeAddress}</span>
                        </div>
                    ` : ''}

                    ${actionBlock}
                </div>
            `;

            this.setFabVisible(wrapper, false);

            if (isNew) {
                requestAnimationFrame(() => {
                    const card = container.querySelector('#tastymap-compact-card');
                    if (card) {
                        card.style.opacity = '1';
                        card.style.transform = 'translateY(0)';
                    }
                });
            }

            const closeBtn = container.querySelector('#tastymap-compact-close');
            if (closeBtn) {
                closeBtn.onclick = () => {
                    this.hideCompactPreview();
                    if (typeof onDismiss === 'function') onDismiss();
                };
            }
        }
    };
})();