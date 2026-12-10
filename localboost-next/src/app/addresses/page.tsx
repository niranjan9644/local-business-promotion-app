'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import {
  collection,
  getDocs,
  addDoc,
  updateDoc,
  deleteDoc,
  doc,
  serverTimestamp,
} from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import { searchLocation, reverseGeocode } from '@/lib/geo';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

interface SavedAddress {
  id: string;
  label: string;
  address: string;
  lat: number;
  lng: number;
  icon: string;
}

const ICONS = ['🏠', '💼', '🏢', '📍', '⭐'];

export default function SavedAddressesPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();
  const [addresses, setAddresses] = useState<SavedAddress[]>([]);
  const [loading, setLoading] = useState(true);
  const [activeAddress, setActiveAddress] = useState<string>('');

  // Form state for Create / Edit
  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [label, setLabel] = useState('Home');
  const [icon, setIcon] = useState('🏠');
  const [address, setAddress] = useState('');
  const [lat, setLat] = useState<number>(13.0827);
  const [lng, setLng] = useState<number>(80.2707);
  const [suggestions, setSuggestions] = useState<Array<{ lat: number; lng: number; display: string }>>([]);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const savedLoc = localStorage.getItem('lb_location');
    if (savedLoc) {
      try {
        setActiveAddress(JSON.parse(savedLoc).address || '');
      } catch (_) {}
    }
  }, []);

  const loadAddresses = async (uid: string) => {
    setLoading(true);
    try {
      const snap = await getDocs(collection(db, 'users', uid, 'savedAddresses'));
      setAddresses(snap.docs.map((d) => ({ id: d.id, ...(d.data() as any) })));
    } catch (err) {
      console.error('[SavedAddresses] load error:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }
    loadAddresses(user.uid);
  }, [user, authLoading, router]);

  useEffect(() => {
    if (!showForm || address.trim().length < 3) {
      setSuggestions([]);
      return;
    }
    const timer = setTimeout(() => {
      searchLocation(address).then(setSuggestions);
    }, 450);
    return () => clearTimeout(timer);
  }, [address, showForm]);

  const openCreate = () => {
    setEditingId(null);
    setLabel('Home');
    setIcon('🏠');
    setAddress('');
    setLat(13.0827);
    setLng(80.2707);
    setError('');
    setShowForm(true);
  };

  const openEdit = (item: SavedAddress) => {
    setEditingId(item.id);
    setLabel(item.label);
    setIcon(item.icon || '📍');
    setAddress(item.address);
    setLat(item.lat);
    setLng(item.lng);
    setError('');
    setShowForm(true);
  };

  const fillFromGPS = () => {
    if (!('geolocation' in navigator)) return;
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        const gLat = pos.coords.latitude;
        const gLng = pos.coords.longitude;
        setLat(gLat);
        setLng(gLng);
        const addr = await reverseGeocode(gLat, gLng);
        setAddress(addr);
        setSuggestions([]);
      },
      () => setError('Unable to read GPS location.')
    );
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    if (!label.trim() || !address.trim()) {
      setError('Label and address are required.');
      return;
    }
    setSaving(true);
    setError('');
    try {
      if (editingId) {
        await updateDoc(doc(db, 'users', user.uid, 'savedAddresses', editingId), {
          label: label.trim(),
          icon,
          address: address.trim(),
          lat,
          lng,
        });
      } else {
        await addDoc(collection(db, 'users', user.uid, 'savedAddresses'), {
          label: label.trim(),
          icon,
          address: address.trim(),
          lat,
          lng,
          createdAt: serverTimestamp(),
        });
      }
      setShowForm(false);
      await loadAddresses(user.uid);
    } catch (err: any) {
      setError(err?.message || 'Failed to save address.');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id: string) => {
    if (!user) return;
    await deleteDoc(doc(db, 'users', user.uid, 'savedAddresses', id));
    setAddresses((prev) => prev.filter((a) => a.id !== id));
  };

  const selectAddress = (addr: SavedAddress) => {
    localStorage.setItem(
      'lb_location',
      JSON.stringify({ lat: addr.lat, lng: addr.lng, address: addr.address })
    );
    window.dispatchEvent(new Event('lb-location-changed'));
    router.push('/');
  };

  return (
    <div className="min-h-screen bg-[#FBF7F0] page-with-bottom-nav">
      <Navbar />
      <div className="navy-header px-5 py-6">
        <div className="max-w-2xl mx-auto flex items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <button
              onClick={() => router.back()}
              className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
            >
              ←
            </button>
            <div>
              <h1 className="text-white font-black text-[18px]">Saved Addresses</h1>
              <p className="text-white/60 text-[11px]">
                Create, edit &amp; select your saved delivery locations
              </p>
            </div>
          </div>
          <button
            onClick={openCreate}
            className="px-3.5 py-2 rounded-xl bg-[#F0632E] text-white text-xs font-black"
          >
            + Add Address
          </button>
        </div>
      </div>

      <div className="max-w-2xl mx-auto px-4 py-5 space-y-4">
        {showForm && (
          <form onSubmit={handleSave} className="app-card space-y-4 border-2 border-[#F0632E]/40">
            <div className="flex items-center justify-between">
              <h2 className="font-black text-sm text-[#111827]">
                {editingId ? 'Edit Saved Address' : 'Add New Address'}
              </h2>
              <button
                type="button"
                onClick={() => setShowForm(false)}
                className="text-xs font-bold text-[#6B7280]"
              >
                Cancel
              </button>
            </div>

            {error && <div className="flash-error text-xs">{error}</div>}

            <div className="flex gap-2">
              {ICONS.map((ic) => (
                <button
                  type="button"
                  key={ic}
                  onClick={() => setIcon(ic)}
                  className={`w-10 h-10 rounded-xl text-lg ${
                    icon === ic ? 'bg-[#F0632E] text-white' : 'bg-[#FBF7F0] border border-[#E5E7EB]'
                  }`}
                >
                  {ic}
                </button>
              ))}
            </div>

            <div>
              <label className="block text-xs font-bold text-[#6B7280] mb-1">
                Label (e.g. Home, Work)
              </label>
              <input
                type="text"
                value={label}
                onChange={(e) => setLabel(e.target.value)}
                required
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
              />
            </div>

            <div>
              <div className="flex items-center justify-between mb-1">
                <label className="text-xs font-bold text-[#6B7280]">Street / Area Address</label>
                <button
                  type="button"
                  onClick={fillFromGPS}
                  className="text-[11px] font-bold text-[#F0632E]"
                >
                  🎯 Use Live GPS
                </button>
              </div>
              <input
                type="text"
                value={address}
                onChange={(e) => setAddress(e.target.value)}
                placeholder="Type to search via Nominatim…"
                required
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
              />
              {suggestions.length > 0 && (
                <div className="mt-1 border border-[#E5E7EB] rounded-xl bg-white max-h-40 overflow-y-auto">
                  {suggestions.map((s, i) => (
                    <button
                      type="button"
                      key={i}
                      onClick={() => {
                        setAddress(s.display.split(', ').slice(0, 3).join(', '));
                        setLat(s.lat);
                        setLng(s.lng);
                        setSuggestions([]);
                      }}
                      className="w-full text-left px-3 py-2 text-xs hover:bg-[#FBF7F0] border-b border-[#F3F4F6] last:border-0"
                    >
                      📍 {s.display}
                    </button>
                  ))}
                </div>
              )}
            </div>

            <button type="submit" disabled={saving} className="btn-primary">
              {saving ? 'Saving…' : editingId ? 'Update Address' : 'Save Address'}
            </button>
          </form>
        )}

        {loading ? (
          <div className="app-card">
            <div className="skeleton h-14 w-full" />
          </div>
        ) : addresses.length === 0 ? (
          <div className="app-card text-center py-10 space-y-3">
            <div className="text-4xl">📍</div>
            <p className="font-bold text-[#111827]">No saved addresses yet</p>
            <p className="text-xs text-[#6B7280]">
              Save your Home or Work address for quick location switching.
            </p>
            <button onClick={openCreate} className="btn-primary max-w-xs mx-auto">
              + Add Your First Address
            </button>
          </div>
        ) : (
          addresses.map((item) => {
            const isSelected = activeAddress === item.address;
            return (
              <div
                key={item.id}
                className={`app-card flex items-center gap-3 ${
                  isSelected ? 'border-2 border-[#F0632E]' : ''
                }`}
              >
                <button
                  onClick={() => selectAddress(item)}
                  className="flex-1 flex items-center gap-3 text-left min-w-0"
                >
                  <div className="w-10 h-10 rounded-xl bg-[#FBF7F0] flex items-center justify-center text-xl flex-shrink-0">
                    {item.icon || '📍'}
                  </div>
                  <div className="min-w-0">
                    <div className="flex items-center gap-2">
                      <strong className="text-[14px] text-[#111827]">{item.label}</strong>
                      {isSelected && <span className="pill-badge !text-[9px]">ACTIVE</span>}
                    </div>
                    <p className="text-[12px] text-[#6B7280] truncate">{item.address}</p>
                  </div>
                </button>
                <div className="flex items-center gap-1.5 flex-shrink-0">
                  <button
                    onClick={() => openEdit(item)}
                    className="px-2.5 py-1.5 rounded-lg bg-[#F3F4F6] text-xs font-bold text-[#111827]"
                  >
                    Edit
                  </button>
                  <button
                    onClick={() => handleDelete(item.id)}
                    className="px-2.5 py-1.5 rounded-lg bg-red-50 text-xs font-bold text-[#EF4444]"
                  >
                    Delete
                  </button>
                </div>
              </div>
            );
          })
        )}
      </div>
      <BottomNav />
    </div>
  );
}
