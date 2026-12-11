'use client';

import React, { useEffect, useState, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import dynamic from 'next/dynamic';
import { doc, getDoc, updateDoc, setDoc, GeoPoint, serverTimestamp } from 'firebase/firestore';
import { geohashForLocation } from 'geofire-common';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import { reverseGeocode, searchLocation } from '@/lib/geo';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

const LeafletPinPicker = dynamic(() => import('@/components/LeafletPinPicker'), {
  ssr: false,
  loading: () => (
    <div className="h-[220px] rounded-2xl bg-[#EAF0ED] flex items-center justify-center text-xs font-bold text-[#6B7280]">
      Loading Map…
    </div>
  ),
});

export default function MerchantSettingsPage() {
  const router = useRouter();
  const { user, profile, loading: authLoading } = useAuth();

  const [bizName, setBizName] = useState('');
  const [phone, setPhone] = useState('');
  const [address, setAddress] = useState('');
  const [description, setDescription] = useState('');
  const [category, setCategory] = useState('Cafe');
  const [lat, setLat] = useState<number>(13.0827);
  const [lng, setLng] = useState<number>(80.2707);
  const [saving, setSaving] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState('');
  const [gpsLoading, setGpsLoading] = useState(false);
  const [gpsStatus, setGpsStatus] = useState('');
  const [addrQuery, setAddrQuery] = useState('');
  const [addrResults, setAddrResults] = useState<Array<{ lat: number; lng: number; display: string }>>([]);
  const [showMapPicker, setShowMapPicker] = useState(true);

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }

    getDoc(doc(db, 'businesses', user.uid))
      .then((snap) => {
        if (snap.exists()) {
          const data = snap.data();
          setBizName(data.name || '');
          setPhone(data.phone || '');
          setAddress(data.address || '');
          setDescription(data.description || '');
          setCategory(data.category || 'Cafe');
          if (typeof data.lat === 'number' && typeof data.lng === 'number') {
            setLat(data.lat);
            setLng(data.lng);
          }
        } else if (profile) {
          setBizName(profile.firstName ? `${profile.firstName}'s Store` : '');
          setPhone(profile.phone || '');
        }
      })
      .catch((err) => console.error('Error fetching business settings:', err));
  }, [user, profile, authLoading, router]);

  useEffect(() => {
    if (!addrQuery || addrQuery.trim().length < 3) {
      setAddrResults([]);
      return;
    }
    const timer = setTimeout(() => {
      searchLocation(addrQuery).then(setAddrResults).catch(() => setAddrResults([]));
    }, 350);
    return () => clearTimeout(timer);
  }, [addrQuery]);

  const handleMapPinChange = useCallback(async (coords: { lat: number; lng: number }) => {
    setLat(coords.lat);
    setLng(coords.lng);
    try {
      const addr = await reverseGeocode(coords.lat, coords.lng);
      if (addr) setAddress(addr);
      setGpsStatus(`Map pin updated (${coords.lat.toFixed(5)}, ${coords.lng.toFixed(5)})`);
    } catch {
      setGpsStatus(`Coordinates updated (${coords.lat.toFixed(5)}, ${coords.lng.toFixed(5)})`);
    }
  }, []);

  const detectStoreGPS = () => {
    if (!('geolocation' in navigator)) {
      setError('Geolocation is not supported in this browser.');
      return;
    }
    setError('');
    setGpsLoading(true);
    setGpsStatus('Waiting for GPS fix…');

    const onPosition = async (pos: GeolocationPosition) => {
      const gLat = pos.coords.latitude;
      const gLng = pos.coords.longitude;
      setLat(gLat);
      setLng(gLng);
      try {
        const addr = await reverseGeocode(gLat, gLng);
        if (addr) setAddress(addr);
        setGpsStatus(`GPS updated (±${Math.round(pos.coords.accuracy)}m)`);
      } catch {
        setGpsStatus(`Coordinates updated (${gLat.toFixed(5)}, ${gLng.toFixed(5)})`);
      } finally {
        setGpsLoading(false);
      }
    };

    const onGeoError = (err: GeolocationPositionError, allowLowAccuracyFallback: boolean) => {
      if (allowLowAccuracyFallback && err.code !== err.PERMISSION_DENIED) {
        navigator.geolocation.getCurrentPosition(
          onPosition,
          (fallbackErr) => {
            setGpsLoading(false);
            setGpsStatus('');
            setError(
              fallbackErr.code === fallbackErr.PERMISSION_DENIED
                ? 'Location permission denied. Allow location access in browser settings.'
                : 'Could not detect GPS location. Check device location services and try again.'
            );
          },
          { enableHighAccuracy: false, timeout: 8000, maximumAge: 60000 }
        );
        return;
      }
      setGpsLoading(false);
      setGpsStatus('');
      setError(
        err.code === err.PERMISSION_DENIED
          ? 'Location permission denied. Allow location access in browser settings.'
          : 'Could not detect GPS location. Check device location services and try again.'
      );
    };

    navigator.geolocation.getCurrentPosition(
      onPosition,
      (err) => onGeoError(err, true),
      { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
    );
  };

  const saveSettings = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setSaving(true);
    setError('');
    setSuccess(false);

    const geohash = geohashForLocation([lat, lng]);
    const payload = {
      name: bizName.trim(),
      phone: phone.trim(),
      address: address.trim(),
      description: description.trim(),
      category,
      lat,
      lng,
      geoPoint: new GeoPoint(lat, lng),
      geohash,
    };

    try {
      const docRef = doc(db, 'businesses', user.uid);
      const existing = await getDoc(docRef);
      if (existing.exists()) {
        await updateDoc(docRef, payload);
      } else {
        await setDoc(docRef, {
          ...payload,
          ownerUid: user.uid,
          status: 'active',
          claimed: true,
          source: 'merchant',
          subscriptionPlan: 'Free',
          ratingAvg: 0,
          ratingCount: 0,
          createdAt: serverTimestamp(),
        });
      }
      setSuccess(true);
    } catch (err: any) {
      setError(err.message || 'Failed to save business settings.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#FBF7F0] page-with-bottom-nav">
      <Navbar />
      <div className="navy-header px-5 py-6">
        <div className="max-w-xl mx-auto flex items-center gap-3">
          <button
            onClick={() => router.back()}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <div>
            <h1 className="text-white font-black text-[18px]">Business Settings</h1>
            <p className="text-white/60 text-[11px]">Manage storefront profile &amp; coordinates</p>
          </div>
        </div>
      </div>

      <div className="px-4 py-5 max-w-xl mx-auto">
        {success && <div className="flash-success mb-4">✅ Storefront settings saved!</div>}
        {error && <div className="flash-error mb-4">{error}</div>}

        <form onSubmit={saveSettings} className="space-y-4">
          <div className="app-card space-y-4">
            <div>
              <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
                Business Name
              </label>
              <input
                type="text"
                value={bizName}
                onChange={(e) => setBizName(e.target.value)}
                required
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
              />
            </div>

            <div>
              <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Category</label>
              <select
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
              >
                <option value="Food">🍴 Food</option>
                <option value="Cafe">☕ Cafe</option>
                <option value="Shops">🛍️ Shops</option>
                <option value="Health">🏥 Health</option>
                <option value="Services">✂️ Services</option>
              </select>
            </div>

            <div>
              <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
                Description
              </label>
              <textarea
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                rows={2}
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E] resize-none"
              />
            </div>

            <div>
              <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
                Phone Number
              </label>
              <input
                type="tel"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
              />
            </div>

            <div>
              <div className="flex items-center justify-between mb-2">
                <label className="text-[12px] font-bold text-[#6B7280]">
                  Store Location (GPS, Map &amp; Address)
                </label>
                <div className="flex items-center gap-3">
                  <button
                    type="button"
                    onClick={() => setShowMapPicker((v) => !v)}
                    className="text-xs font-bold text-[#12122B]"
                  >
                    {showMapPicker ? 'Hide Map' : '🗺️ Pick on Map'}
                  </button>
                  <button
                    type="button"
                    onClick={detectStoreGPS}
                    disabled={gpsLoading}
                    className="text-xs font-bold text-[#F0632E] disabled:opacity-60"
                  >
                    {gpsLoading ? '📡 Detecting GPS…' : '🎯 Use Current GPS'}
                  </button>
                </div>
              </div>

              <div className="relative mb-2">
                <input
                  type="text"
                  value={addrQuery}
                  onChange={(e) => setAddrQuery(e.target.value)}
                  placeholder="🔍 Search store address or locality (e.g. T. Nagar, Chennai)…"
                  className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] bg-[#FBF7F0] text-xs outline-none focus:border-[#F0632E]"
                />
                {addrResults.length > 0 && (
                  <div className="absolute left-0 right-0 top-full mt-1 bg-white border border-[#E5E7EB] rounded-xl shadow-lg z-20 max-h-48 overflow-y-auto">
                    {addrResults.map((item, i) => (
                      <button
                        key={i}
                        type="button"
                        onClick={() => {
                          setLat(item.lat);
                          setLng(item.lng);
                          setAddress(item.display.split(', ').slice(0, 3).join(', '));
                          setAddrQuery('');
                          setAddrResults([]);
                          setGpsStatus('Address selected on map');
                        }}
                        className="w-full text-left px-3 py-2 text-xs hover:bg-[#FFF5F0] border-b border-[#F3F4F6] last:border-b-0"
                      >
                        📍 {item.display}
                      </button>
                    ))}
                  </div>
                )}
              </div>

              {showMapPicker && (
                <div className="relative h-[220px] rounded-2xl overflow-hidden border border-[#E5E7EB] mb-2">
                  <LeafletPinPicker center={{ lat, lng }} onCenterChange={handleMapPinChange} />
                  <div className="pointer-events-none absolute inset-0 flex items-center justify-center z-[500]">
                    <span className="text-3xl -mt-6 drop-shadow">📍</span>
                  </div>
                </div>
              )}

              <textarea
                value={address}
                onChange={(e) => setAddress(e.target.value)}
                rows={2}
                placeholder="Or enter storefront address manually"
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E] resize-none"
              />
              <div className="flex items-center justify-between mt-1">
                <p className="text-[10px] text-[#9CA3AF]">
                  Coordinates: {lat.toFixed(5)}, {lng.toFixed(5)}
                </p>
                {gpsStatus && <p className="text-[10px] font-bold text-[#10B981]">{gpsStatus}</p>}
              </div>
            </div>
          </div>

          <button type="submit" className="btn-primary" disabled={saving}>
            {saving ? 'Saving…' : 'Save Business Profile →'}
          </button>
        </form>
      </div>
      <BottomNav />
    </div>
  );
}
