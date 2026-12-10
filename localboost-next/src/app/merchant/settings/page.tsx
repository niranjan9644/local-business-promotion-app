'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { doc, getDoc, updateDoc, setDoc, GeoPoint, serverTimestamp } from 'firebase/firestore';
import { geohashForLocation } from 'geofire-common';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import { reverseGeocode } from '@/lib/geo';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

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

  const detectStoreGPS = () => {
    if (!('geolocation' in navigator)) return;
    navigator.geolocation.getCurrentPosition(async (pos) => {
      const gLat = pos.coords.latitude;
      const gLng = pos.coords.longitude;
      setLat(gLat);
      setLng(gLng);
      const addr = await reverseGeocode(gLat, gLng);
      setAddress(addr);
    });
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
              <div className="flex items-center justify-between mb-1">
                <label className="text-[12px] font-bold text-[#6B7280]">
                  Storefront Address
                </label>
                <button
                  type="button"
                  onClick={detectStoreGPS}
                  className="text-xs font-bold text-[#F0632E]"
                >
                  🎯 Use Current GPS
                </button>
              </div>
              <textarea
                value={address}
                onChange={(e) => setAddress(e.target.value)}
                rows={2}
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E] resize-none"
              />
              <p className="text-[10px] text-[#9CA3AF] mt-1">
                Coordinates: {lat.toFixed(5)}, {lng.toFixed(5)}
              </p>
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
