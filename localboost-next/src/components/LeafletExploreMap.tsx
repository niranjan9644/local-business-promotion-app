'use client';

import { useEffect, useRef } from 'react';
import { GeoResult } from '@/lib/geo';
import 'leaflet/dist/leaflet.css';
import 'leaflet.markercluster/dist/MarkerCluster.Default.css';
import L from 'leaflet';
import { MarkerClusterGroup } from 'leaflet.markercluster';

interface Props {
  center: { lat: number; lng: number };
  businesses: GeoResult[];
  selectedBizId?: string | null;
  onBusinessSelect: (id: string) => void;
  onDirections: (id: string) => void;
}

function fixLeafletIcons() {
  // @ts-ignore
  delete L.Icon.Default.prototype._getIconUrl;
  L.Icon.Default.mergeOptions({
    iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
    iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
    shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
  });
}

const MAPTILER_KEY = process.env.NEXT_PUBLIC_MAPTILER_KEY || '';

export default function LeafletExploreMap({
  center,
  businesses,
  selectedBizId,
  onBusinessSelect,
  onDirections,
}: Props) {
  const mapRef = useRef<L.Map | null>(null);
  const containerRef = useRef<HTMLDivElement>(null);
  const clusterGroupRef = useRef<MarkerClusterGroup | null>(null);
  const userMarkerRef = useRef<L.Marker | null>(null);
  const markerByIdRef = useRef<Map<string, L.Marker>>(new Map());

  useEffect(() => {
    if (!containerRef.current) return;
    fixLeafletIcons();

    if (!mapRef.current) {
      const map = L.map(containerRef.current, {
        center: [center.lat, center.lng],
        zoom: 14,
        zoomControl: true,
      });

      if (MAPTILER_KEY && MAPTILER_KEY !== 'get_from_maptiler_com') {
        L.tileLayer(
          `https://api.maptiler.com/maps/streets-v2/{z}/{x}/{y}.png?key=${MAPTILER_KEY}`,
          {
            attribution: '© MapTiler © OpenStreetMap contributors',
            maxZoom: 19,
            tileSize: 512,
            zoomOffset: -1,
          }
        ).addTo(map);
      } else {
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
          attribution: '© OpenStreetMap contributors',
          maxZoom: 19,
        }).addTo(map);
      }

      mapRef.current = map;
    } else {
      mapRef.current.setView([center.lat, center.lng], mapRef.current.getZoom());
    }

    const map = mapRef.current;

    // User location marker
    if (userMarkerRef.current) {
      userMarkerRef.current.remove();
    }
    const userIcon = L.divIcon({
      className: '',
      html: `<div style="width:16px;height:16px;background:#3B82F6;border-radius:50%;border:3px solid white;box-shadow:0 0 0 6px rgba(59,130,246,0.3)"></div>`,
      iconSize: [16, 16],
      iconAnchor: [8, 8],
    });
    userMarkerRef.current = L.marker([center.lat, center.lng], { icon: userIcon })
      .addTo(map)
      .bindPopup('<b>You are here</b>');

    // Marker cluster group for dense areas
    if (clusterGroupRef.current) {
      map.removeLayer(clusterGroupRef.current as unknown as L.Layer);
    }

    const clusterGroup = new MarkerClusterGroup({
      chunkedLoading: true,
      maxClusterRadius: 48,
      spiderfyOnMaxZoom: true,
      showCoverageOnHover: false,
      iconCreateFunction: (cluster) => {
        const count = cluster.getChildCount();
        return L.divIcon({
          html: `<div class="lb-cluster-badge" style="width:36px;height:36px;">${count}</div>`,
          className: '',
          iconSize: L.point(36, 36),
        });
      },
    });

    markerByIdRef.current.clear();

    // Render up to 2,000 nearest markers into MarkerClusterGroup for smooth clustering
    businesses.slice(0, 2000).forEach((biz) => {
      const lat =
        biz.data.lat ??
        biz.data.latitude ??
        biz.data.geoPoint?.latitude ??
        biz.data.geoPoint?._latitude;
      const lng =
        biz.data.lng ??
        biz.data.longitude ??
        biz.data.geoPoint?.longitude ??
        biz.data.geoPoint?._longitude;
      if (typeof lat !== 'number' || typeof lng !== 'number') return;

      const label = (biz.data.name || 'Store').slice(0, 18);
      const isSelected = selectedBizId === biz.id;
      const bg = isSelected ? '#12122B' : '#F0632E';
      const bizIcon = L.divIcon({
        className: '',
        html: `<div style="background:${bg};color:white;font-size:11px;font-weight:800;padding:4px 9px;border-radius:10px;white-space:nowrap;border:2px solid white;box-shadow:0 3px 8px rgba(0,0,0,0.3)">${label}</div>`,
        iconSize: [0, 0],
        iconAnchor: [0, 0],
      });

      const escapedName = String(biz.data.name || 'Local Store').replace(/</g, '&lt;');
      const escapedCategory = String(biz.data.category || '').replace(/</g, '&lt;');

      const marker = L.marker([lat, lng], { icon: bizIcon }).bindPopup(`
        <div style="font-family:'Plus Jakarta Sans',sans-serif;min-width:190px">
          <p style="font-weight:800;font-size:14px;margin:0 0 4px 0;color:#111827">${escapedName}</p>
          <p style="font-size:11px;color:#6B7280;margin:0 0 8px 0">${escapedCategory} · ${biz.distanceKm.toFixed(2)} km</p>
          <div style="display:flex;gap:6px">
            <button onclick="window._lbSelectBiz('${biz.id}')" style="background:#F0632E;color:white;border:none;padding:6px 12px;border-radius:8px;font-size:11px;font-weight:700;cursor:pointer">Storefront →</button>
            <button onclick="window._lbDirections('${biz.id}')" style="background:#12122B;color:white;border:none;padding:6px 12px;border-radius:8px;font-size:11px;font-weight:700;cursor:pointer">Directions 🗺️</button>
          </div>
        </div>
      `);

      markerByIdRef.current.set(biz.id, marker);
      clusterGroup.addLayer(marker);
    });

    map.addLayer(clusterGroup as unknown as L.Layer);
    clusterGroupRef.current = clusterGroup;

    (window as any)._lbSelectBiz = onBusinessSelect;
    (window as any)._lbDirections = onDirections;

    if (selectedBizId && markerByIdRef.current.has(selectedBizId)) {
      const selectedMarker = markerByIdRef.current.get(selectedBizId)!;
      map.panTo(selectedMarker.getLatLng());
    }
  }, [center, businesses, selectedBizId, onBusinessSelect, onDirections]);

  useEffect(() => {
    return () => {
      if (mapRef.current) {
        mapRef.current.remove();
        mapRef.current = null;
      }
    };
  }, []);

  return <div ref={containerRef} style={{ width: '100%', height: '100%', minHeight: 420 }} />;
}
