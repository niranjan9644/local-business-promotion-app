'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { queryNearbyBusinesses, GeoResult } from '@/lib/geo';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

export default function DirectionsPickerPage() {
  const [businesses, setBusinesses] = useState<GeoResult[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const saved = localStorage.getItem('lb_location');
    let lat = 13.0827,
      lng = 80.2707;
    if (saved) {
      try {
        const p = JSON.parse(saved);
        if (typeof p.lat === 'number' && typeof p.lng === 'number') {
          lat = p.lat;
          lng = p.lng;
        }
      } catch (_) {}
    }
    queryNearbyBusinesses(lat, lng, 60, 40)
      .then((res) => setBusinesses(res.slice(0, 50)))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav">
      <Navbar />
      <div className="navy-header px-5 py-6">
        <div className="max-w-3xl mx-auto">
          <h1 className="text-white font-black text-xl">OSRM GPS Directions</h1>
          <p className="text-white/65 text-xs mt-1">
            Select a nearby business to calculate live walking or driving directions
          </p>
        </div>
      </div>

      <div className="max-w-3xl mx-auto w-full px-4 py-6 space-y-3">
        {loading ? (
          <div className="app-card">
            <div className="skeleton h-12 w-full" />
          </div>
        ) : businesses.length === 0 ? (
          <div className="app-card text-center py-8">
            <p className="text-sm font-bold text-[#111827]">No nearby businesses loaded yet.</p>
            <Link href="/explore" className="text-xs font-bold text-[#F0632E] mt-2 inline-block">
              Open Explore Map →
            </Link>
          </div>
        ) : (
          businesses.map((b) => (
            <Link
              key={b.id}
              href={`/directions/${b.id}`}
              className="app-card flex items-center justify-between gap-3 hover:border-[#F0632E] transition-colors"
            >
              <div className="min-w-0">
                <p className="font-black text-sm text-[#111827] truncate">{b.data.name}</p>
                <p className="text-xs text-[#6B7280] truncate">{b.data.address}</p>
              </div>
              <span className="text-xs font-black text-[#F0632E] whitespace-nowrap">
                Route ({b.distanceKm.toFixed(1)} km) →
              </span>
            </Link>
          ))
        )}
      </div>
      <BottomNav />
    </div>
  );
}
