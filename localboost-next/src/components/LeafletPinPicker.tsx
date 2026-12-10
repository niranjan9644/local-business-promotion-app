// src/components/LeafletPinPicker.tsx
'use client';

import { useEffect, useRef } from 'react';
import 'leaflet/dist/leaflet.css';
import L from 'leaflet';

interface Props {
  center: { lat: number; lng: number };
  onCenterChange: (coords: { lat: number; lng: number }) => void;
}

const MAPTILER_KEY = process.env.NEXT_PUBLIC_MAPTILER_KEY || '';

export default function LeafletPinPicker({ center, onCenterChange }: Props) {
  const containerRef = useRef<HTMLDivElement>(null);
  const mapRef = useRef<L.Map | null>(null);
  const lastProgrammaticCenter = useRef<{ lat: number; lng: number } | null>(null);

  useEffect(() => {
    if (!containerRef.current || mapRef.current) return;

    const map = L.map(containerRef.current, {
      center: [center.lat, center.lng],
      zoom: 16,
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

    map.on('moveend', () => {
      const c = map.getCenter();
      lastProgrammaticCenter.current = { lat: c.lat, lng: c.lng };
      onCenterChange({ lat: c.lat, lng: c.lng });
    });

    mapRef.current = map;

    return () => {
      map.remove();
      mapRef.current = null;
    };
  }, []);

  useEffect(() => {
    if (!mapRef.current) return;
    const last = lastProgrammaticCenter.current;
    if (
      !last ||
      Math.abs(last.lat - center.lat) > 0.0001 ||
      Math.abs(last.lng - center.lng) > 0.0001
    ) {
      mapRef.current.setView([center.lat, center.lng], mapRef.current.getZoom());
    }
  }, [center]);

  return (
    <div
      ref={containerRef}
      style={{ width: '100%', height: '100%', minHeight: 360 }}
    />
  );
}
