'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

const MENU_ITEMS = [
  { icon: '✏️', label: 'Edit Profile', href: '/profile/edit' },
  { icon: '❤️', label: 'Favourites & Deals', href: '/deals' },
  { icon: '🧾', label: 'Redemption History', href: '/history' },
  { icon: '🎁', label: 'Loyalty Points', href: '/loyalty' },
  { icon: '📍', label: 'Saved Addresses', href: '/addresses' },
  { icon: '🔔', label: 'Notifications', href: '/notifications' },
  { icon: '🏪', label: 'Merchant Console', href: '/merchant/dashboard' },
  { icon: 'ℹ️', label: 'About LocalBoost', href: '/about' },
];

export default function ProfilePage() {
  const router = useRouter();
  const { user, profile, loading, signOut } = useAuth();
  const [locLabel, setLocLabel] = useState('Location not set');

  useEffect(() => {
    const saved = localStorage.getItem('lb_location');
    if (saved) {
      try {
        const parsed = JSON.parse(saved);
        if (parsed.address) setLocLabel(parsed.address);
      } catch (_) {}
    }
  }, []);

  useEffect(() => {
    if (!loading && !user) {
      router.push('/auth/login');
    }
  }, [loading, user, router]);

  if (loading || !user || !profile) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-[#FBF7F0]">
        <div className="text-center">
          <div className="text-4xl mb-3">👤</div>
          <p className="font-bold text-[#6B7280] mb-4">Loading your profile…</p>
        </div>
      </div>
    );
  }

  const displayName =
    `${profile.firstName} ${profile.lastName}`.trim() ||
    user.displayName ||
    user.email ||
    'LocalBoost User';

  return (
    <div className="min-h-screen bg-[#FBF7F0] page-with-bottom-nav">
      <Navbar />

      <div className="top-back-bar">
        <button
          onClick={() => router.back()}
          className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
        >
          ←
        </button>
        <span className="font-bold text-[16px]">My Profile</span>
      </div>

      <div className="max-w-2xl mx-auto px-4 py-4 space-y-4">
        {/* Navy User Card matching index.html */}
        <div className="app-card flex items-center gap-4 bg-[#12122B] text-white border-none">
          <div className="w-14 h-14 rounded-full bg-[#F0632E] text-white flex items-center justify-center text-2xl font-black flex-shrink-0">
            {displayName[0].toUpperCase()}
          </div>
          <div className="min-w-0 flex-1">
            <div className="flex items-center gap-2 flex-wrap">
              <h2 className="font-black text-[18px] truncate">{displayName}</h2>
              <span className="px-2 py-0.5 rounded-full text-[10px] font-black uppercase bg-white/15 text-[#FCD34D]">
                {profile.role === 'business_owner' ? '🏪 Business Owner' : '🛒 Customer'}
              </span>
            </div>
            <p className="text-xs text-white/80 truncate">{user.email}</p>
            <p className="text-[11px] text-white/90 mt-1 truncate">📍 {locLabel}</p>
          </div>
        </div>

        {/* 3-Stat Column Card matching index.html */}
        <div className="app-card flex justify-around items-center text-center py-4 px-2">
          <div className="flex-1">
            <div className="text-[20px] font-black text-[#F0632E]">{profile.dealsUsed ?? 0}</div>
            <div className="text-[11.5px] text-[#6B7280] font-semibold mt-0.5">Deals used</div>
          </div>
          <div className="w-px h-8 bg-[#E5E7EB]" />
          <div className="flex-1">
            <div className="text-[20px] font-black text-[#F0632E]">
              {profile.loyaltyPoints ?? 0}
            </div>
            <div className="text-[11.5px] text-[#6B7280] font-semibold mt-0.5">Loyalty pts</div>
          </div>
          <div className="w-px h-8 bg-[#E5E7EB]" />
          <div className="flex-1">
            <div className="text-[20px] font-black text-[#F0632E]">
              ₹{profile.totalSaved ?? 0}
            </div>
            <div className="text-[11.5px] text-[#6B7280] font-semibold mt-0.5">Total saved</div>
          </div>
        </div>

        {/* Menu Rows */}
        <div className="app-card !p-0 overflow-hidden divide-y divide-[#E5E7EB]">
          {MENU_ITEMS.map((item) => (
            <Link
              key={item.href}
              href={item.href}
              className="flex items-center gap-3 px-4 py-3.5 hover:bg-[#FBF7F0] transition-colors"
            >
              <div className="w-9 h-9 rounded-full bg-[rgba(240,99,46,0.15)] text-[#F0632E] flex items-center justify-center text-base">
                {item.icon}
              </div>
              <span className="font-bold text-[13.5px] text-[#111827] flex-1">{item.label}</span>
              <span className="text-[#6B7280] text-sm">›</span>
            </Link>
          ))}
        </div>

        <button
          onClick={async () => {
            await signOut();
            router.push('/auth/login');
          }}
          className="btn-primary bg-white !text-[#EF4444] border border-[#FCA5A5] hover:!bg-red-50"
        >
          🚪 Log Out
        </button>
      </div>

      <BottomNav />
    </div>
  );
}
