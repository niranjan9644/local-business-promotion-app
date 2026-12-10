'use client';

import React from 'react';
import Link from 'next/link';

export default function OnboardingPage() {
  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
      <div className="navy-header px-5 py-4 flex items-center justify-between">
        <Link href="/" className="flex items-center gap-2 text-white font-black text-lg">
          <span className="w-8 h-8 rounded-xl bg-[#F0632E] flex items-center justify-center text-sm">
            ⚡
          </span>
          <span>Local|Boost</span>
        </Link>
        <Link href="/auth/login" className="text-xs font-bold text-white/80 hover:text-white">
          Sign In
        </Link>
      </div>

      <div className="flex-1 flex flex-col items-center justify-center px-6 py-12 text-center">
        <div className="max-w-md w-full bg-white rounded-3xl border border-[#E5E7EB] p-8 shadow-sm space-y-5">
          <div className="text-6xl">📍</div>
          <h1 className="font-black text-[24px] text-[#111827]">
            Discover Nearby Flash Deals
          </h1>
          <p className="text-[14px] text-[#6B7280] leading-relaxed">
            Find exclusive discounts from local businesses within walking distance of your live
            GPS location.
          </p>

          <div className="grid grid-cols-3 gap-2 pt-2 text-left">
            <div className="p-3 rounded-2xl bg-[#FBF7F0] border border-[#E5E7EB]">
              <div className="text-lg mb-1">🗺️</div>
              <p className="text-[11px] font-black text-[#111827]">Live Radar</p>
              <p className="text-[10px] text-[#6B7280]">Geohash nearby search</p>
            </div>
            <div className="p-3 rounded-2xl bg-[#FBF7F0] border border-[#E5E7EB]">
              <div className="text-lg mb-1">🏷️</div>
              <p className="text-[11px] font-black text-[#111827]">Flash Deals</p>
              <p className="text-[10px] text-[#6B7280]">Instant QR vouchers</p>
            </div>
            <div className="p-3 rounded-2xl bg-[#FBF7F0] border border-[#E5E7EB]">
              <div className="text-lg mb-1">⭐</div>
              <p className="text-[11px] font-black text-[#111827]">Loyalty Pts</p>
              <p className="text-[10px] text-[#6B7280]">Earn on every claim</p>
            </div>
          </div>

          <div className="pt-2 space-y-3">
            <Link href="/" className="btn-primary">
              Get Started →
            </Link>
            <Link
              href="/auth/register"
              className="block w-full py-3 rounded-xl border border-[#E5E7EB] text-sm font-bold text-[#111827] hover:bg-[#F9FAFB]"
            >
              Create Free Account
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}
