(function () {
    window.TastyMapBridge = {
        map: null,
        userLocationSourceId: "user-location-source",
        isMapLibreLoaded: false,
        lastZoomLevel: null,
        resizeObserver: null,
        resizeTimerId: null,
        lastContainerSize: { w: 0, h: 0 },

        animator: {
            lastLat: 0,
            lastLng: 0,
            lastBearing: 0,
            requestID: null
        },

        theme: {
            isDark: true,
            textColor: '#F8FAFC',
            haloColor: '#0F172A',
            haloWidth: 2.0
        },

        isStyleReady: false,

        ROUTE_THEMES: {
            light: {
                main: '#FF6B4A',
                casing: '#FFFFFF',
                connector: '#1E3A8A'
            },
            dark: {
                main: '#FF6B4A',
                casing: '#0F172A',
                connector: '#82A0FF'
            }
        },

        getRouteColors: function () {
            return this.theme.isDark ? this.ROUTE_THEMES.dark : this.ROUTE_THEMES.light;
        },

        applyRouteTheme: function () {
            if (!this.map) return;
            const colors = this.getRouteColors();

            if (this.map.getLayer('route-connector-layer')) {
                this.map.setPaintProperty('route-connector-layer', 'line-color', colors.connector);
            }
            if (this.map.getLayer('route-casing-layer')) {
                this.map.setPaintProperty('route-casing-layer', 'line-color', colors.casing);
            }
            if (this.map.getLayer('route-main-layer')) {
                this.map.setPaintProperty('route-main-layer', 'line-color', colors.main);
            }
        },

        iconLoadToken: 0,

        ICON_SPECS: [
            { id: 'tm_restaurant', file: 'ic_restaurant.svg', w: 36, h: 38, fallback: '#001970', isArrow: false },
            { id: 'tm_cafe', file: 'ic_cafe.svg', w: 36, h: 38, fallback: '#D97706', isArrow: false },
            { id: 'tm_bakery', file: 'ic_bakery.svg', w: 36, h: 38, fallback: '#F5A623', isArrow: false },
            { id: 'tm_default', file: 'ic_default.svg', w: 36, h: 38, fallback: '#00A86B', isArrow: false },
            { id: 'tm_selected_search_pin', file: 'ic_selected_search_pin.svg', w: 46, h: 54, fallback: '#FF6B4A', isArrow: false },
            { id: 'user-arrow-icon', file: 'ic_user_location_marker.svg', w: 64, h: 64, fallback: '#82A0FF', isArrow: true }
        ],

        loadSvgAt2x: async function (path, w, h) {
            const img = new Image();
            img.crossOrigin = 'anonymous';
            img.src = path;
            await img.decode();

            const canvas = document.createElement('canvas');
            canvas.width = w * 2;
            canvas.height = h * 2;
            const ctx = canvas.getContext('2d');
            ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
            return ctx.getImageData(0, 0, canvas.width, canvas.height);
        },

        registerAllIcons: async function () {
            if (!this.map) return;
            const token = ++this.iconLoadToken;
            const folder = this.theme.isDark ? 'dark' : 'light';

            await Promise.all(
                this.ICON_SPECS.map(async ({ id, file, w, h, fallback, isArrow }) => {
                    const path = `icons/${folder}/${file}`;
                    let imageData;
                    try {
                        imageData = await this.loadSvgAt2x(path, w, h);
                    } catch (e) {
                        console.warn(`TastyMap -> İkon yüklenemedi (${path}), fallback çiziliyor:`, e);
                        imageData = this.createFallbackIcon(fallback, isArrow);
                    }

                    // Hızlı tema geçişinde eski async yüklemenin yeniyi ezmesini önle
                    if (!this.map || token !== this.iconLoadToken) return;

                    if (this.map.hasImage(id)) {
                        try {
                            this.map.updateImage(id, imageData);
                        } catch (_) {
                            this.map.removeImage(id);
                            this.map.addImage(id, imageData, { pixelRatio: 2 });
                        }
                    } else {
                        this.map.addImage(id, imageData, { pixelRatio: 2 });
                    }
                })
            );

            if (this.map && token === this.iconLoadToken) {
                this.map.triggerRepaint();
            }
        },

        setTheme: function (isDark, textColor, haloColor, haloWidth) {
            const modeChanged = this.theme.isDark !== isDark;
            this.theme = { isDark, textColor, haloColor, haloWidth };

            if (this.map && this.map.getLayer('restaurant-layer')) {
                this.map.setPaintProperty('restaurant-layer', 'text-color', textColor);
                this.map.setPaintProperty('restaurant-layer', 'text-halo-color', haloColor);
                this.map.setPaintProperty('restaurant-layer', 'text-halo-width', haloWidth);
            }
            if (this.map && this.isStyleReady) {
                this.applyRouteTheme();
                if (modeChanged) {
                    this.registerAllIcons();
                }
            }
            window.TastyMapOverlays?.onThemeChanged();
        },

        // Android'deki Expression.step(zoom, 0, min_zoom -> 1) mantığının MapLibre GL JS karşılığı
        buildMinZoomOpacityExpression: function () {
            const minZoom = ['to-number', ['coalesce', ['get', 'min_zoom'], 13], 13];
            const expr = [
                'step',
                ['zoom'],
                ['case', ['<=', minZoom, 10], 1, 0]
            ];
            for (let z = 10.5; z <= 18; z += 0.5) {
                expr.push(z, ['case', ['<=', minZoom, z], 1, 0]);
            }
            expr.push(18.5, 1);
            return expr;
        },

        // Opacity: 0 olan (görünmez) pinlerin tıklama ve hover olaylarını yakalamasını engeller
        getVisibleFeatures: function (features) {
            if (!this.map || !features || features.length === 0) return [];
            const currentZoom = this.map.getZoom();
            const effectiveZoom = currentZoom >= 18.5
                ? Infinity
                : Math.min(18, Math.max(10, Math.floor(currentZoom * 2) / 2));

            return features.filter((f) => {
                const rawMin = f.properties?.min_zoom;
                const parsed = rawMin !== undefined && rawMin !== null ? Number(rawMin) : 13;
                const minZoom = Number.isFinite(parsed) ? parsed : 13;
                return minZoom <= effectiveZoom;
            });
        },

        loadMapLibreSdk: function () {
            return new Promise((resolve, reject) => {
                if (window.maplibregl || this.isMapLibreLoaded) {
                    this.isMapLibreLoaded = true;
                    resolve(null);
                    return;
                }

                const link = document.createElement('link');
                link.rel = 'stylesheet';
                link.href = 'https://unpkg.com/maplibre-gl@3.6.2/dist/maplibre-gl.css';
                document.head.appendChild(link);

                const script = document.createElement('script');
                script.src = 'https://unpkg.com/maplibre-gl@3.6.2/dist/maplibre-gl.js';
                script.type = 'text/javascript';
                script.onload = () => {
                    this.isMapLibreLoaded = true;
                    resolve(null);
                };
                script.onerror = (err) => {
                    reject(new Error("MapLibre GL JS yüklenemedi: " + err));
                };
                document.head.appendChild(script);
            });
        },

        // İkon dosyası bulunamazsa pinlerin tamamen kaybolmaması için geçici daire/ok üretir
        createFallbackIcon: function (color, isArrow) {
            const size = 48;
            const canvas = document.createElement('canvas');
            canvas.width = size;
            canvas.height = size;
            const ctx = canvas.getContext('2d');

            if (isArrow) {
                ctx.fillStyle = color;
                ctx.strokeStyle = '#FFFFFF';
                ctx.lineWidth = 3;
                ctx.beginPath();
                ctx.moveTo(size / 2, 6);
                ctx.lineTo(size - 10, size - 8);
                ctx.lineTo(size / 2, size - 16);
                ctx.lineTo(10, size - 8);
                ctx.closePath();
                ctx.fill();
                ctx.stroke();
            } else {
                ctx.fillStyle = color;
                ctx.strokeStyle = '#FFFFFF';
                ctx.lineWidth = 4;
                ctx.beginPath();
                ctx.arc(size / 2, size / 2, 16, 0, Math.PI * 2);
                ctx.fill();
                ctx.stroke();
            }
            return ctx.getImageData(0, 0, size, size);
        },

        setupRestaurantLayers: function () {
            if (!this.map) return;

            if (!this.map.getSource('restaurant-source')) {
                this.map.addSource('restaurant-source', {
                    type: 'geojson',
                    data: { type: "FeatureCollection", features: [] }
                });
            }

            if (!this.map.getLayer('restaurant-layer')) {
                const minZoomOpacity = this.buildMinZoomOpacityExpression();

                this.map.addLayer({
                    id: 'restaurant-layer',
                    type: 'symbol',
                    source: 'restaurant-source',
                    layout: {
                        'icon-image': [
                            'match',
                            ['downcase', ['coalesce', ['get', 'category'], '']],
                            'bakery', 'tm_bakery',
                            'cafe', 'tm_cafe',
                            'restaurant', 'tm_restaurant',
                            'tm_default'
                        ],
                        'icon-anchor': 'bottom',
                        'icon-offset': [0, 0],
                        'icon-size': 1.0,
                        'icon-allow-overlap': true,
                        'icon-ignore-placement': true,

                        'text-field': ['get', 'name'],
                        'text-anchor': 'top',
                        'text-offset': [0, 0.45],
                        'text-size': 12,
                        'text-allow-overlap': false,
                        'text-optional': true
                    },
                    paint: {
                        'text-color': this.theme.textColor,
                        'text-halo-color': this.theme.haloColor,
                        'text-halo-width': this.theme.haloWidth,
                        'text-halo-blur': 0.5,
                        'icon-opacity': minZoomOpacity,
                        'text-opacity': minZoomOpacity
                    }
                });
            }
        },

        setupRouteLayers: function () {
            if (!this.map) return;
            const emptyLine = { type: "FeatureCollection", features: [] };
            const colors = this.getRouteColors();

            if (!this.map.getSource('route-connector-source')) {
                this.map.addSource('route-connector-source', { type: 'geojson', data: emptyLine });
                this.map.addLayer({
                    id: 'route-connector-layer',
                    type: 'line',
                    source: 'route-connector-source',
                    layout: { 'line-join': 'round', 'line-cap': 'round' },
                    paint: {
                        'line-color': colors.connector,
                        'line-width': 4.5,
                        'line-dasharray': [0.01, 1.8],
                        'line-opacity': 0.9
                    }
                });
            }

            if (!this.map.getSource('route-main-source')) {
                this.map.addSource('route-main-source', { type: 'geojson', data: emptyLine });

                this.map.addLayer({
                    id: 'route-casing-layer',
                    type: 'line',
                    source: 'route-main-source',
                    layout: { 'line-join': 'round', 'line-cap': 'round' },
                    paint: {
                        'line-color': colors.casing,
                        'line-width': 8.5,
                        'line-opacity': 1.0
                    }
                });

                this.map.addLayer({
                    id: 'route-main-layer',
                    type: 'line',
                    source: 'route-main-source',
                    layout: { 'line-join': 'round', 'line-cap': 'round' },
                    paint: {
                        'line-color': colors.main,
                        'line-width': 5.0,
                        'line-opacity': 1.0
                    }
                });
            }
        },

        setupSelectedPinLayer: function () {
            if (!this.map) return;

            if (!this.map.getSource('selected-pin-source')) {
                this.map.addSource('selected-pin-source', {
                    type: 'geojson',
                    data: { type: "FeatureCollection", features: [] }
                });
            }

            if (!this.map.getLayer('selected-pin-layer')) {
                this.map.addLayer({
                    id: 'selected-pin-layer',
                    type: 'symbol',
                    source: 'selected-pin-source',
                    layout: {
                        'icon-image': 'tm_selected_search_pin',
                        'icon-size': 1.0,
                        'icon-anchor': 'bottom',
                        'icon-offset': [0, 3],
                        'icon-allow-overlap': true,
                        'icon-ignore-placement': true
                    }
                });
            }
        },

        setupUserLocationLayer: function () {
            if (!this.map) return;

            if (!this.map.getSource(this.userLocationSourceId)) {
                this.map.addSource(this.userLocationSourceId, {
                    type: 'geojson',
                    data: {
                        type: "Feature",
                        geometry: { type: "Point", coordinates: [0, 0] },
                        properties: { bearing: 0 }
                    }
                });
            }

            if (!this.map.getLayer('user-location-layer')) {
                this.map.addLayer({
                    id: 'user-location-layer',
                    type: 'symbol',
                    source: this.userLocationSourceId,
                    layout: {
                        'icon-image': 'user-arrow-icon',
                        'icon-size': 1.0,
                        'icon-anchor': 'center',
                        'icon-offset': [0, 0],
                        'icon-rotate': ['get', 'bearing'],
                        'icon-rotation-alignment': 'map',
                        'icon-pitch-alignment': 'map',
                        'icon-allow-overlap': true,
                        'icon-ignore-placement': true
                    }
                });
            }
        },

        initializeMap: async function (container, mapUrl) {
            this.destroyMap();
            const el = typeof container === 'string' ? document.getElementById(container) : container;
            if (!el) throw new Error("DOM konteyneri bulunamadı");

            await this.loadMapLibreSdk();

            return new Promise((resolve, reject) => {
                let settled = false;
                let styleLoaded = false;

                const safeResolve = () => {
                    if (settled) return;
                    settled = true;
                    resolve(null);
                };
                const safeReject = (err) => {
                    if (settled) return;
                    settled = true;
                    reject(err);
                };

                try {
                    this.map = new maplibregl.Map({
                        container: el,
                        style: mapUrl,
                        center: [32.49, 37.87],
                        zoom: 12,
                        trackResize: false,
                        antialias: true,
                        pixelRatio: Math.max(window.devicePixelRatio || 1, 2),
                        transformRequest: (url) => ({
                            url: url,
                            credentials: 'omit'
                        })
                    });

                    if (typeof ResizeObserver !== 'undefined') {
                        this.resizeObserver = new ResizeObserver((entries) => {
                            const entry = entries[0];
                            if (!entry || !this.map) return;

                            const w = Math.round(entry.contentRect.width);
                            const h = Math.round(entry.contentRect.height);
                            if (w <= 0 || h <= 0) {
                                this.lastContainerSize = { w: 0, h: 0 };
                                return;
                            }
                            if (w === this.lastContainerSize.w && h === this.lastContainerSize.h) return;

                            this.lastContainerSize.w = w;
                            this.lastContainerSize.h = h;

                            if (this.resizeTimerId) clearTimeout(this.resizeTimerId);
                            this.resizeTimerId = setTimeout(() => {
                                this.resizeTimerId = null;
                                if (!this.map) return;
                                const container = this.map.getContainer();
                                if (!container || container.clientWidth <= 0 || container.clientHeight <= 0) return;
                                this.map.resize();
                                this.map.triggerRepaint();
                            }, 100);
                        });
                        this.resizeObserver.observe(el);
                    }

                    this.map.once('style.load', async () => {
                        styleLoaded = true;
                        this.isStyleReady = true;
                        try {
                            await this.registerAllIcons();
                            this.setupRouteLayers();
                            this.setupRestaurantLayers();
                            this.setupSelectedPinLayer();
                            this.setupUserLocationLayer();
                            if (this.map) {
                                this.map.resize();
                                this.map.triggerRepaint();
                                window.TastyMapOverlays?.syncAll();
                            }
                            safeResolve();
                        } catch (setupErr) {
                            safeReject(setupErr);
                        }
                    });

                    this.map.on('error', (e) => {
                        const msg = e?.error?.message || "";
                        if (styleLoaded || msg.includes('Source layer') || e?.sourceId) {
                            console.warn("TastyMap -> Önemsiz MapLibre uyarısı:", msg);
                            return;
                        }
                        safeReject(e?.error || new Error("MapLibre stil yükleme hatası"));
                    });
                } catch (err) {
                    safeReject(err);
                }
            });
        },

        destroyMap: function () {
            window.TastyMapOverlays?.detachAll();
            if (this.animator.requestID) {
                cancelAnimationFrame(this.animator.requestID);
                this.animator.requestID = null;
            }
            this.animator.lastLat = 0;
            this.animator.lastLng = 0;
            this.animator.lastBearing = 0;
            this.lastZoomLevel = null;
            this.isStyleReady = false;
            this.iconLoadToken++;

            if (this.resizeObserver) {
                this.resizeObserver.disconnect();
                this.resizeObserver = null;
            }
            if (this.resizeTimerId) {
                clearTimeout(this.resizeTimerId);
                this.resizeTimerId = null;
            }
            this.lastContainerSize = { w: 0, h: 0 };

            if (this.map) {
                this.map.remove();
                this.map = null;
            }
        },

        resize: function () {
            if (this.map) this.map.resize();
        },

        jumpTo: function (lat, lng, zoom) {
            if (!this.map) return;
            this.map.jumpTo({ center: [lng, lat], zoom: zoom });
        },

        flyTo: function (lat, lng, zoom) {
            if (!this.map) return;
            const opts = { center: [lng, lat], duration: 1000, essential: true };
            if (zoom >= 0) opts.zoom = zoom;
            this.map.easeTo(opts);
        },

        updateGeoJson: function (sourceId, data) {
            if (!this.map) return;
            const source = this.map.getSource(sourceId);
            if (!source) return;
            try {
                const parsed = typeof data === 'string' ? JSON.parse(data) : data;
                source.setData(parsed);
            } catch (e) {
                console.error(`GeoJSON parse hatası (${sourceId}):`, e);
            }
        },

        drawRoute: function (mainJson, startJson, endJson, targetPlaceId) {
            if (!this.map) return;
            try {
                const mainCoords = JSON.parse(mainJson);
                const startCoords = JSON.parse(startJson);
                const endCoords = JSON.parse(endJson);
                if (!mainCoords || mainCoords.length === 0) return;

                if (targetPlaceId && this.map.getLayer('restaurant-layer')) {
                    this.map.setFilter('restaurant-layer', [
                        '==', ['to-string', ['get', 'id']], String(targetPlaceId)
                    ]);
                }

                const mainSrc = this.map.getSource('route-main-source');
                if (mainSrc) {
                    mainSrc.setData({
                        type: "Feature",
                        geometry: { type: "LineString", coordinates: mainCoords },
                        properties: {}
                    });
                }

                const connSrc = this.map.getSource('route-connector-source');
                if (connSrc) {
                    const features = [];
                    if (startCoords.length >= 2) {
                        features.push({
                            type: "Feature",
                            geometry: { type: "LineString", coordinates: startCoords },
                            properties: {}
                        });
                    }
                    if (endCoords.length >= 2) {
                        features.push({
                            type: "Feature",
                            geometry: { type: "LineString", coordinates: endCoords },
                            properties: {}
                        });
                    }
                    connSrc.setData({ type: "FeatureCollection", features: features });
                }

                const bounds = new maplibregl.LngLatBounds();
                startCoords.forEach(c => bounds.extend(c));
                mainCoords.forEach(c => bounds.extend(c));
                endCoords.forEach(c => bounds.extend(c));
                this.map.fitBounds(bounds, { padding: 100, duration: 1200, maxZoom: 17 });
            } catch (e) {
                console.error("TastyMap -> Rota çizim hatası:", e);
            }
        },

        clearRoute: function () {
            if (!this.map) return;
            if (this.map.getLayer('restaurant-layer')) {
                this.map.setFilter('restaurant-layer', null);
            }
            const empty = { type: "FeatureCollection", features: [] };
            this.map.getSource('route-main-source')?.setData(empty);
            this.map.getSource('route-connector-source')?.setData(empty);
        },

        showSelectedPin: function (placeId, lat, lng) {
            if (!this.map) return;
            if (this.map.getLayer('restaurant-layer')) {
                this.map.setFilter(
                    'restaurant-layer',
                    placeId ? ['!=', ['to-string', ['get', 'id']], String(placeId)] : null
                );
            }
            this.map.getSource('selected-pin-source')?.setData({
                type: "FeatureCollection",
                features: [{
                    type: "Feature",
                    geometry: { type: "Point", coordinates: [lng, lat] },
                    properties: {}
                }]
            });
        },

        clearSelectedPin: function () {
            if (!this.map) return;
            if (this.map.getLayer('restaurant-layer')) {
                this.map.setFilter('restaurant-layer', null);
            }
            this.map.getSource('selected-pin-source')?.setData({
                type: "FeatureCollection",
                features: []
            });
        },

        updateUserMarker: function (lat, lng, bearing) {
            const self = this;
            if (!self.map) return;

            const startLat = self.animator.lastLat === 0 ? lat : self.animator.lastLat;
            const startLng = self.animator.lastLng === 0 ? lng : self.animator.lastLng;
            const startBearing = self.animator.lastBearing;

            const startTime = performance.now();
            const duration = 1000;

            if (self.animator.requestID) cancelAnimationFrame(self.animator.requestID);

            function animate(currentTime) {
                if (!self.map) return;
                const fraction = Math.min((currentTime - startTime) / duration, 1);
                const currentLat = startLat + (lat - startLat) * fraction;
                const currentLng = startLng + (lng - startLng) * fraction;
                const currentBearing = startBearing + (bearing - startBearing) * fraction;

                const source = self.map.getSource(self.userLocationSourceId);
                if (source) {
                    source.setData({
                        type: "Feature",
                        geometry: { type: "Point", coordinates: [currentLng, currentLat] },
                        properties: { bearing: currentBearing }
                    });
                }

                self.animator.lastLat = currentLat;
                self.animator.lastLng = currentLng;
                self.animator.lastBearing = currentBearing;

                if (fraction < 1) {
                    self.animator.requestID = requestAnimationFrame(animate);
                } else {
                    self.animator.requestID = null;
                }
            }
            self.animator.requestID = requestAnimationFrame(animate);
        },

        onMarkerClick: function (layerId, callback) {
            if (!this.map) return;
            this.map.on('click', layerId, (e) => {
                const visible = this.getVisibleFeatures(e.features);
                if (visible.length > 0) {
                    const feature = visible[0];
                    const coords = feature.geometry?.coordinates || [0, 0];
                    const payload = Object.assign({}, feature.properties, {
                        longitude: coords[0],
                        latitude: coords[1]
                    });
                    callback(JSON.stringify(payload));
                }
            });
            this.map.on('mousemove', layerId, (e) => {
                const visible = this.getVisibleFeatures(e.features);
                this.map.getCanvas().style.cursor = visible.length > 0 ? 'pointer' : '';
            });
            this.map.on('mouseleave', layerId, () => {
                this.map.getCanvas().style.cursor = '';
            });
        },

        setOnCameraIdleListener: function (callback) {
            if (!this.map) return;
            this.map.on('moveend', () => {
                const center = this.map.getCenter();
                this.lastZoomLevel = this.map.getZoom();
                callback(center.lat, center.lng, this.lastZoomLevel);
            });
        },

        setOnZoomChangedListener: function (callback) {
            if (!this.map) return;
            this.map.on('move', () => {
                const currentZoom = this.map.getZoom();
                if (this.lastZoomLevel === null) {
                    this.lastZoomLevel = currentZoom;
                    return;
                }
                if (Math.abs(currentZoom - this.lastZoomLevel) > 0.05) {
                    this.lastZoomLevel = currentZoom;
                    callback();
                }
            });
        },

        setOnMapClickListener: function (callback) {
            if (!this.map) return;
            this.map.on('click', (e) => {
                const layers = this.map.getLayer('restaurant-layer') ? ['restaurant-layer'] : [];
                const rawFeatures = layers.length
                    ? this.map.queryRenderedFeatures(e.point, { layers })
                    : [];
                const visible = this.getVisibleFeatures(rawFeatures);
                if (visible.length === 0) {
                    callback();
                }
            });
        }
    };
})();