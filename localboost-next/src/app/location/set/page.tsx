'use client';

import React, { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { getDocs, collection } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import { searchLocation, reverseGeocode } from '@/lib/geo';

interface SavedAddress {
  id: string;
  label: string;
  icon: string;
  address: string;
  lat: number;
  lng: number;
}

function useDebounce<T>(val: T, ms: number) {
  const [dv, setDv] = useState(val);
  useEffect(() => {
    const t = setTimeout(() => setDv(val), ms);
    return () => clearTimeout(t);
  }, [val, ms]);
  return dv;
}

export default function SetLocationPage() {
  const router = useRouter();
  const { user } = useAuth();
  const [query, setQuery] = useState('');
  const [suggestions, setSuggestions] = useState<
    Array<{ lat: number; lng: number; display: string }>
  >([]);
  const [gpsStatus, setGpsStatus] = useState<'idle' | 'locating' | 'granted' | 'denied'>('idle');
  const [gpsDetail, setGpsDetail] = useState('Uses your device\'s live GPS');
  const [savedAddresses, setSavedAddresses] = useState<SavedAddress[]>([]);
  const [loadingSaved, setLoadingSaved] = useState(false);
  const debouncedQuery = useDebounce(query, 400);

  // Load saved addresses from Firestore
  useEffect(() => {
    if (!user) return;
    setLoadingSaved(true);
    getDocs(collection(db, 'users', user.uid, 'savedAddresses'))
      .then((snap) => {
        setSavedAddresses(snap.docs.map((d) => ({ id: d.id, ...d.data() } as SavedAddress)));
      })
      .finally(() => setLoadingSaved(false));
  }, [user]);

  // Nominatim autocomplete
  useEffect(() => {
    if (!debouncedQuery || debouncedQuery.trim().length < 3) {
      setSuggestions([]);
      return;
    }
    searchLocation(debouncedQuery).then(setSuggestions);
  }, [debouncedQuery]);

  const selectSuggestion = (lat: number, lng: number, address: string) => {
    localStorage.setItem('lb_pending_location', JSON.stringify({ lat, lng, address }));
    router.push('/location/confirm');
  };

  const useCurrentLocation = () => {
    if (!('geolocation' in navigator)) {
      setGpsStatus('denied');
      setGpsDetail("Geolocation isn't supported in this browser.");
      return;
    }
    setGpsStatus('locating');
    setGpsDetail('Waiting for GPS fix');
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        const { latitude: lat, longitude: lng, accuracy } = pos.coords;
        setGpsStatus('granted');
        setGpsDetail(`±${Math.round(accuracy)}m accuracy`);
        const address = await reverseGeocode(lat, lng);
        localStorage.setItem('lb_pending_location', JSON.stringify({ lat, lng, address }));
        router.push('/location/confirm');
      },
      (err) => {
        setGpsStatus('denied');
        setGpsDetail(
          err.code === err.PERMISSION_DENIED
            ? 'Location permission denied. Enable it in your browser settings to auto-detect.'
            : 'Could not get your location. Try again or search manually.'
        );
      },
      { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
    );
  };

  const selectSaved = (addr: SavedAddress) => {
    if (!addr.lat && !addr.lng) return;
    localStorage.setItem(
      'lb_pending_location',
      JSON.stringify({ lat: addr.lat, lng: addr.lng, address: addr.address })
    );
    router.push('/location/confirm');
  };

  return (
    <div className="min-h-screen bg-[#FBF7F0]">
      <div className="navy-header px-5 pt-6 pb-4">
        <div className="max-w-2xl mx-auto">
          <div className="flex items-center gap-3 mb-4">
            <button
              onClick={() => router.back()}
              className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white text-base"
            >
              ←
            </button>
            <h1 className="text-white font-black text-[17px]">Set Delivery Location</h1>
          </div>
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search for area, street, locality..."
            autoComplete="off"
            className="w-full px-4 py-3 rounded-xl bg-white/10 text-white placeholder-white/50 text-sm outline-none border border-white/10 focus:border-white/30"
          />
        </div>
      </div>

      <div className="max-w-2xl mx-auto pb-10">
        {/* Autocomplete suggestions */}
        {suggestions.length > 0 && (
          <div className="bg-white mx-4 rounded-b-2xl shadow-lg overflow-hidden border border-t-0 border-[#E5E7EB]">
            {suggestions.map((s, i) => (
              <button
                key={i}
                onClick={() => selectSuggestion(s.lat, s.lng, s.display)}
                className="w-full flex gap-3 items-start px-4 py-3 text-left border-b border-[#E5E7EB] last:border-0 hover:bg-[#FBF7F0] transition-colors"
              >
                <span className="text-[#F0632E] text-base mt-0.5">📍</span>
                <div>
                  <p className="font-bold text-[13px] text-[#111827]">{s.display.split(',')[0]}</p>
                  <p className="text-[11px] text-[#6B7280] mt-0.5 line-clamp-1">{s.display}</p>
                </div>
              </button>
            ))}
          </div>
        )}

        {/* Use Current Location */}
        <button
          onClick={useCurrentLocation}
          className="flex items-center gap-3 w-[calc(100%-32px)] mx-4 mt-4 p-4 bg-white rounded-2xl border border-[#E5E7EB] hover:border-[#F0632E] transition-colors text-left"
        >
          <div className="w-10 h-10 rounded-xl bg-[rgba(240,99,46,0.15)] text-[#F0632E] flex items-center justify-center text-lg flex-shrink-0">
            {gpsStatus === 'locating' ? '⏳' : gpsStatus === 'granted' ? '✅' : gpsStatus === 'denied' ? '⚠️' : '🎯'}
          </div>
          <div>
            <p className="font-black text-[14px] text-[#111827]">
              {gpsStatus === 'locating'
                ? 'Locating…'
                : gpsStatus === 'granted'
                ? 'Current location found'
                : 'Use current location'}
            </p>
            <p className="text-[11.5px] text-[#6B7280]">{gpsDetail}</p>
          </div>
        </button>

        {gpsStatus !== 'idle' && (
          <div
            className={`mx-4 mt-2 px-3 py-2 rounded-xl text-[12px] font-semibold ${
              gpsStatus === 'locating'
                ? 'bg-yellow-50 text-yellow-800'
                : gpsStatus === 'granted'
                ? 'bg-emerald-50 text-emerald-800'
                : 'bg-red-50 text-red-800'
            }`}
          >
            {gpsStatus === 'locating' && 'Requesting your device location…'}
            {gpsStatus === 'granted' && 'GPS fix acquired — opening pin confirmation…'}
            {gpsStatus === 'denied' && gpsDetail}
          </div>
        )}

        {/* Saved Addresses */}
        <div className="mx-4 mt-6">
          <div className="flex items-center justify-between mb-2">
            <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest">
              Saved Addresses
            </p>
            <Link href="/addresses" className="text-[12px] font-bold text-[#F0632E]">
              Manage Addresses →
            </Link>
          </div>

          {!user ? (
            <div className="app-card text-center py-5">
              <p className="text-xs text-[#6B7280]">
                Sign in to save and reuse your Home &amp; Work addresses.
              </p>
              <Link href="/auth/login" className="text-xs font-bold text-[#F0632E] mt-2 inline-block">
                Sign In →
              </Link>
            </div>
          ) : loadingSaved ? (
            <div className="app-card space-y-2">
              <div className="skeleton h-4 w-32" />
              <div className="skeleton h-3 w-48" />
            </div>
          ) : savedAddresses.length === 0 ? (
            <div className="app-card text-center py-5">
              <p className="text-xs text-[#6B7280]">No saved addresses yet.</p>
              <Link href="/addresses" className="text-xs font-bold text-[#F0632E] mt-2 inline-block">
                + Add Home or Work Address
              </Link>
            </div>
          ) : (
            <div className="bg-white rounded-2xl border border-[#E5E7EB] divide-y divide-[#F3F4F6]">
              {savedAddresses.map((addr) => (
                <button
                  key={addr.id}
                  onClick={() => selectSaved(addr)}
                  className="flex items-center gap-3 w-full py-3.5 px-4 hover:bg-[#FBF7F0] text-left transition-colors"
                >
                  <div className="w-9 h-9 rounded-full bg-[#FBF7F0] flex items-center justify-center text-base flex-shrink-0">
                    {addr.icon || '📍'}
                  </div>
                  <div className="flex-1 min-w-0">
                    <p className="font-bold text-[13px] text-[#111827]">{addr.label}</p>
                    <p className="text-[11.5px] text-[#6B7280] truncate">{addr.address}</p>
                  </div>
                  <span className="text-[#9CA3AF]">›</span>
                </button>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
