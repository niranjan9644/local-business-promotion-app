'use client';

import { useEffect, useRef } from 'react';
import 'leaflet/dist/leaflet.css';
import L from 'leaflet';

interface Props {
  from: { lat: number; lng: number };
  to: { lat: number; lng: number };
  routeGeoJSON: GeoJSON.Geometry | null;
}

const MAPTILER_KEY = process.env.NEXT_PUBLIC_MAPTILER_KEY || '';

export default function LeafletRouteMap({ from, to, routeGeoJSON }: Props) {
  const mapRef = useRef<L.Map | null>(null);
  const containerRef = useRef<HTMLDivElement>(null);
  const routeLayerRef = useRef<L.GeoJSON | null>(null);
  const markersRef = useRef<L.Marker[]>([]);

  useEffect(() => {
    if (!containerRef.current) return;

    // @ts-ignore
    delete L.Icon.Default.prototype._getIconUrl;
    L.Icon.Default.mergeOptions({
      iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
      iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
      shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
    });

    if (!mapRef.current) {
      const map = L.map(containerRef.current, {
        center: [from.lat, from.lng],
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
      setTimeout(() => map.invalidateSize(), 150);
    }

    const map = mapRef.current;

    markersRef.current.forEach((m) => m.remove());
    markersRef.current = [];

    const userIcon = L.divIcon({
      className: '',
      html: `<div style="width:14px;height:14px;background:#3B82F6;border-radius:50%;border:2px solid white;box-shadow:0 0 0 5px rgba(59,130,246,0.3)"></div>`,
      iconSize: [14, 14],
      iconAnchor: [7, 7],
    });
    markersRef.current.push(
      L.marker([from.lat, from.lng], { icon: userIcon }).addTo(map).bindPopup('Your Location')
    );

    const destIcon = L.divIcon({
      className: '',
      html: `<div style="font-size:30px;line-height:1">📍</div>`,
      iconSize: [30, 30],
      iconAnchor: [15, 30],
    });
    markersRef.current.push(
      L.marker([to.lat, to.lng], { icon: destIcon }).addTo(map).bindPopup('Destination')
    );

    if (routeGeoJSON) {
      if (routeLayerRef.current) routeLayerRef.current.remove();
      routeLayerRef.current = L.geoJSON(routeGeoJSON as any, {
        style: {
          color: '#F0632E',
          weight: 5,
          opacity: 0.9,
          lineCap: 'round',
          lineJoin: 'round',
        },
      }).addTo(map);

      const bounds = routeLayerRef.current.getBounds();
      if (bounds.isValid()) {
        map.fitBounds(bounds, { padding: [30, 30] });
      }
    } else {
      map.fitBounds(
        [
          [from.lat, from.lng],
          [to.lat, to.lng],
        ],
        { padding: [40, 40] }
      );
    }
  }, [from, to, routeGeoJSON]);

  useEffect(() => {
    return () => {
      if (mapRef.current) {
        mapRef.current.remove();
        mapRef.current = null;
      }
    };
  }, []);

  return <div ref={containerRef} style={{ width: '100%', height: '100%' }} />;
}
