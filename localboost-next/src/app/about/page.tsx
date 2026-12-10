'use client';

import React from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import Navbar from '@/components/Navbar';
import Footer from '@/components/Footer';
import BottomNav from '@/components/BottomNav';

export default function AboutPage() {
  const router = useRouter();

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav md:pb-0">
      <Navbar />
      <div className="navy-header px-5 py-6">
        <div className="max-w-2xl mx-auto flex items-center gap-3">
          <button
            onClick={() => router.back()}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <div>
            <h1 className="text-white font-black text-[18px]">About LocalBoost</h1>
            <p className="text-white/60 text-[11px]">Hyperlocal Deals &amp; Real Location Platform</p>
          </div>
        </div>
      </div>

      <main className="max-w-2xl mx-auto w-full px-4 py-6 space-y-4 flex-1">
        <div className="app-card text-center py-7">
          <div className="w-16 h-16 bg-[#F0632E] rounded-3xl mx-auto flex items-center justify-center text-3xl text-white shadow-lg mb-3">
            ⚡
          </div>
          <h2 className="font-black text-[24px] text-[#111827]">Local|Boost</h2>
          <p className="text-[12px] font-bold text-[#F0632E] uppercase tracking-widest mt-1">
            Hyperlocal Commerce Platform
          </p>
          <p className="text-[13px] text-[#6B7280] mt-3 leading-relaxed max-w-md mx-auto">
            LocalBoost connects neighborhood businesses with nearby shoppers through live geohash
            discovery, flash deals, QR voucher redemption, loyalty points, and turn-by-turn OSRM
            directions.
          </p>
        </div>

        <div className="app-card space-y-3">
          <h3 className="font-black text-[15px] text-[#111827]">Platform Architecture</h3>
          <div className="flex items-start gap-3">
            <span className="text-xl">📍</span>
            <div>
              <strong className="text-[13px] text-[#111827] block">Geohash &amp; Leaflet Maps</strong>
              <p className="text-[11.5px] text-[#6B7280]">
                Geofire-common proximity queries with Leaflet marker clustering, MapTiler tiles,
                Nominatim geocoding, and OSRM routing.
              </p>
            </div>
          </div>
          <div className="flex items-start gap-3">
            <span className="text-xl">⚡</span>
            <div>
              <strong className="text-[13px] text-[#111827] block">Firebase &amp; Cloud Functions</strong>
              <p className="text-[11.5px] text-[#6B7280]">
                Real-time Firestore collections (/businesses, /offers, /redemptions,
                /analytics_events, /reviews) and OTP email verification.
              </p>
            </div>
          </div>
          <div className="flex items-start gap-3">
            <span className="text-xl">📷</span>
            <div>
              <strong className="text-[13px] text-[#111827] block">In-Browser QR Validation</strong>
              <p className="text-[11.5px] text-[#6B7280]">
                Live camera QR voucher scanning via jsQR &amp; BarcodeDetector validated against
                Firestore records.
              </p>
            </div>
          </div>
        </div>

        <Link href="/" className="btn-primary">
          Explore LocalBoost →
        </Link>
      </main>

      <Footer />
      <BottomNav />
    </div>
  );
}
