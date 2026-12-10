'use client';

import React, { useState, useEffect, useRef, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import dynamic from 'next/dynamic';
import { doc, updateDoc } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import { reverseGeocode } from '@/lib/geo';

const LeafletPinPicker = dynamic(() => import('@/components/LeafletPinPicker'), {
  ssr: false,
  loading: () => (
    <div className="w-full h-full flex items-center justify-center bg-[#EAF0ED]">
      <span className="text-xs font-bold text-[#6B7280]">Loading Map…</span>
    </div>
  ),
});

interface PendingLocation {
  lat: number;
  lng: number;
  address: string;
}

export default function ConfirmLocationPage() {
  const router = useRouter();
  const { user } = useAuth();

  const [mapAnchor, setMapAnchor] = useState<{ lat: number; lng: number }>({
    lat: 13.0827,
    lng: 80.2707,
  });
  const [addressText, setAddressText] = useState('Locating…');
  const [saving, setSaving] = useState(false);
  const geocodeTimer = useRef<ReturnType<typeof setTimeout> | null>(null);

  useEffect(() => {
    const raw =
      localStorage.getItem('lb_pending_location') || localStorage.getItem('lb_location');
    if (raw) {
      try {
        const parsed: PendingLocation = JSON.parse(raw);
        if (parsed.lat && parsed.lng) {
          setMapAnchor({ lat: parsed.lat, lng: parsed.lng });
          if (parsed.address) {
            setAddressText(parsed.address);
          } else {
            reverseGeocode(parsed.lat, parsed.lng).then(setAddressText);
          }
          return;
        }
      } catch (_) {}
    }

    if ('geolocation' in navigator) {
      navigator.geolocation.getCurrentPosition(
        async (pos) => {
          const coords = { lat: pos.coords.latitude, lng: pos.coords.longitude };
          setMapAnchor(coords);
          const addr = await reverseGeocode(coords.lat, coords.lng);
          setAddressText(addr);
        },
        () => {
          reverseGeocode(13.0827, 80.2707).then(setAddressText);
        },
        { enableHighAccuracy: true, timeout: 8000 }
      );
    } else {
      reverseGeocode(13.0827, 80.2707).then(setAddressText);
    }
  }, []);

  const scheduleGeocode = useCallback((lat: number, lng: number) => {
    if (geocodeTimer.current) clearTimeout(geocodeTimer.current);
    setAddressText('Locating…');
    geocodeTimer.current = setTimeout(async () => {
      const addr = await reverseGeocode(lat, lng);
      setAddressText(addr);
    }, 450);
  }, []);

  const handleCenterChange = useCallback(
    (coords: { lat: number; lng: number }) => {
      setMapAnchor(coords);
      scheduleGeocode(coords.lat, coords.lng);
    },
    [scheduleGeocode]
  );

  const recenterOnGPS = () => {
    if (!('geolocation' in navigator)) return;
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        const coords = { lat: pos.coords.latitude, lng: pos.coords.longitude };
        setMapAnchor(coords);
        scheduleGeocode(coords.lat, coords.lng);
      },
      () => {},
      { enableHighAccuracy: true, timeout: 10000 }
    );
  };

  const confirmLocation = async () => {
    setSaving(true);
    const resolvedAddress =
      addressText && addressText !== 'Locating…'
        ? addressText
        : `${mapAnchor.lat.toFixed(4)}°, ${mapAnchor.lng.toFixed(4)}°`;

    const locationData = {
      lat: mapAnchor.lat,
      lng: mapAnchor.lng,
      address: resolvedAddress,
    };
    localStorage.setItem('lb_location', JSON.stringify(locationData));
    localStorage.removeItem('lb_pending_location');
    window.dispatchEvent(new Event('lb-location-changed'));

    if (user) {
      try {
        await updateDoc(doc(db, 'users', user.uid), {
          'location.lat': mapAnchor.lat,
          'location.lng': mapAnchor.lng,
          'location.address': resolvedAddress,
        });
      } catch (_) {}
    }

    setSaving(false);
    router.push('/');
  };

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
      <div className="top-back-bar">
        <button
          onClick={() => router.back()}
          className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white text-base"
        >
          ←
        </button>
        <h1 className="text-white font-black text-[16px]">Confirm Location</h1>
      </div>

      <div className="max-w-2xl mx-auto w-full flex-1 flex flex-col">
        {/* Draggable Leaflet Map with Fixed Center Pin */}
        <div className="relative w-full h-[380px] sm:h-[440px] overflow-hidden border-b border-[#E5E7EB]">
          <LeafletPinPicker center={mapAnchor} onCenterChange={handleCenterChange} />

          <span className="absolute top-3 left-1/2 -translate-x-1/2 bg-[#12122B]/85 text-white text-[11px] font-bold px-3 py-1 rounded-full z-[400] pointer-events-none">
            Drag map to adjust pin
          </span>

          {/* Fixed Pin Overlay */}
          <div
            className="absolute top-1/2 left-1/2 pointer-events-none z-[400]"
            style={{ transform: 'translate(-50%, -100%)' }}
          >
            <span className="text-[38px] drop-shadow-md">📍</span>
          </div>
          <div
            className="absolute top-1/2 left-1/2 pointer-events-none z-[399]"
            style={{
              transform: 'translate(-50%, 4px)',
              width: 14,
              height: 6,
              background: 'rgba(0,0,0,0.3)',
              borderRadius: '50%',
            }}
          />

          <button
            onClick={recenterOnGPS}
            title="Recenter on my GPS"
            className="absolute bottom-4 right-4 w-10 h-10 bg-white rounded-xl shadow-lg flex items-center justify-center text-lg z-[400] border border-[#E5E7EB]"
          >
            🎯
          </button>
        </div>

        {/* Confirm Address Card */}
        <div className="m-4 p-4 bg-white rounded-2xl border border-[#E5E7EB]">
          <p className="text-[10px] font-black text-[#F0632E] uppercase tracking-widest mb-1">
            Delivering to
          </p>
          <p className="text-[14.5px] font-bold text-[#111827]">{addressText}</p>
          <p className="text-[11px] text-[#6B7280] mt-1">
            {mapAnchor.lat.toFixed(5)}, {mapAnchor.lng.toFixed(5)}
          </p>
        </div>

        <div className="px-4 pb-8">
          <button className="btn-primary" onClick={confirmLocation} disabled={saving}>
            {saving ? 'Saving Location…' : 'Confirm & Continue →'}
          </button>
        </div>
      </div>
    </div>
  );
}
