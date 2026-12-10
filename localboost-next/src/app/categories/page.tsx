'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { queryNearbyBusinesses, GeoResult, CHENNAI_CENTER } from '@/lib/geo';
import { CATEGORIES, matchesCategory } from '@/lib/categories';
import Navbar from '@/components/Navbar';
import Footer from '@/components/Footer';
import BottomNav from '@/components/BottomNav';

export default function CategoriesPage() {
  const [businesses, setBusinesses] = useState<GeoResult[]>([]);
  const [loading, setLoading] = useState(true);
  const [quotaError, setQuotaError] = useState<string | null>(null);

  useEffect(() => {
    const saved = localStorage.getItem('lb_location');
    let lat = CHENNAI_CENTER.lat;
    let lng = CHENNAI_CENTER.lng;
    if (saved) {
      try {
        const p = JSON.parse(saved);
        if (typeof p.lat === 'number' && typeof p.lng === 'number') {
          lat = p.lat;
          lng = p.lng;
        }
      } catch (_) {}
    }

    queryNearbyBusinesses(lat, lng, 60, 100)
      .then((res) => setBusinesses(res))
      .catch((err) => {
        console.error('Error fetching businesses:', err);
        if (err?.name === 'FirestoreQuotaError') {
          setQuotaError(
            'Firestore daily read quota (Spark 50,000 reads/day) is currently exhausted. Live category counts will populate once quota resets at midnight PT or on Blaze plan.'
          );
        }
      })
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav md:pb-0">
      <Navbar />

      <div className="navy-header px-5 py-8">
        <div className="max-w-5xl mx-auto">
          <h1 className="text-white font-black text-2xl sm:text-3xl">Categories Directory</h1>
          <p className="text-white/65 text-xs sm:text-sm mt-1">
            Browse all 6 local business categories across Chennai (including 15+ km radius)
          </p>
        </div>
      </div>

      <main className="max-w-5xl mx-auto w-full px-4 py-8 flex-1 space-y-4">
        {quotaError && <div className="flash-error">⏳ {quotaError}</div>}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {CATEGORIES.map((cat) => {
            const count =
              cat.slug === 'all'
                ? businesses.length
                : businesses.filter((b) =>
                    matchesCategory(b.data.category, b.data.name, cat.slug)
                  ).length;
            return (
              <Link
                key={cat.id}
                href={`/category/${cat.slug}`}
                className="app-card hover:border-[#F0632E] hover:shadow-md transition-all flex items-center gap-4 group"
              >
                <div className="navy-icon-tile text-2xl group-hover:scale-105 transition-transform">
                  {cat.icon}
                </div>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center justify-between gap-2">
                    <h2 className="font-black text-[15px] text-[#111827] group-hover:text-[#F0632E] transition-colors">
                      {cat.label}
                    </h2>
                    <span className="pill-badge !text-[10px]">
                      {loading ? '…' : count.toLocaleString()}
                    </span>
                  </div>
                  <p className="text-xs text-[#6B7280] mt-1 line-clamp-2">{cat.description}</p>
                </div>
              </Link>
            );
          })}
        </div>
      </main>

      <Footer />
      <BottomNav />
    </div>
  );
}
