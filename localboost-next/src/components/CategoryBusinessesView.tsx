// src/components/CategoryBusinessesView.tsx
'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { queryNearbyBusinesses, GeoResult, CHENNAI_CENTER } from '@/lib/geo';
import { getCategoryBySlug, matchesCategory, getBusinessEmoji, CATEGORIES } from '@/lib/categories';
import Navbar from '@/components/Navbar';
import Footer from '@/components/Footer';
import BottomNav from '@/components/BottomNav';

interface Props {
  categorySlug: string;
}

export default function CategoryBusinessesView({ categorySlug }: Props) {
  const meta = getCategoryBySlug(categorySlug) || CATEGORIES[0];
  const [businesses, setBusinesses] = useState<GeoResult[]>([]);
  const [radiusKm, setRadiusKm] = useState(60);
  const [visibleCount, setVisibleCount] = useState(36);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [quotaError, setQuotaError] = useState<string | null>(null);

  useEffect(() => {
    let lat = CHENNAI_CENTER.lat;
    let lng = CHENNAI_CENTER.lng;
    const saved = localStorage.getItem('lb_location');
    if (saved) {
      try {
        const p = JSON.parse(saved);
        if (typeof p.lat === 'number' && typeof p.lng === 'number') {
          lat = p.lat;
          lng = p.lng;
        }
      } catch (_) {}
    }

    setLoading(true);
    setQuotaError(null);
    queryNearbyBusinesses(lat, lng, radiusKm, 100)
      .then((res) => {
        setBusinesses(
          res.filter((b) => matchesCategory(b.data.category, b.data.name, meta.slug))
        );
      })
      .catch((err) => {
        console.error('[Category View Error]:', err);
        setBusinesses([]);
        if (err?.name === 'FirestoreQuotaError') {
          setQuotaError(
            'Firestore daily read quota (Spark 50,000 reads/day) is currently exhausted. Live businesses will appear once quota resets at midnight PT or on Blaze plan.'
          );
        }
      })
      .finally(() => setLoading(false));
  }, [meta.slug, radiusKm]);

  const filtered = businesses.filter((b) => {
    const q = search.toLowerCase().trim();
    if (!q) return true;
    return (
      (b.data.name || '').toLowerCase().includes(q) ||
      (b.data.address || '').toLowerCase().includes(q)
    );
  });

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav md:pb-0">
      <Navbar />

      <div className="navy-header px-5 py-8">
        <div className="max-w-5xl mx-auto">
          <div className="flex items-center gap-3 mb-2">
            <span className="text-3xl">{meta.icon}</span>
            <div>
              <h1 className="text-white font-black text-2xl">{meta.label}</h1>
              <p className="text-white/65 text-xs mt-0.5">{meta.description}</p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2 mt-4">
            {CATEGORIES.map((c) => (
              <Link
                key={c.id}
                href={`/category/${c.slug}`}
                className={`px-3 py-1.5 rounded-full text-xs font-bold transition-colors ${
                  c.slug === meta.slug
                    ? 'bg-[#F0632E] text-white'
                    : 'bg-white/10 text-white/80 hover:bg-white/20'
                }`}
              >
                {c.icon} {c.shortLabel}
              </Link>
            ))}
          </div>
        </div>
      </div>

      <main className="max-w-5xl mx-auto w-full px-4 py-6 flex-1 space-y-5">
        <div className="flex flex-col sm:flex-row gap-3 items-stretch sm:items-center justify-between">
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder={`Search ${filtered.length.toLocaleString()} businesses in ${meta.label}…`}
            className="flex-1 px-4 py-2.5 rounded-xl bg-white border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
          />
          <div className="flex items-center gap-1.5">
            {[
              { label: '5 km', value: 5 },
              { label: '15 km', value: 15 },
              { label: '30 km', value: 30 },
              { label: '50+ km', value: 60 },
            ].map((opt) => (
              <button
                key={opt.value}
                onClick={() => setRadiusKm(opt.value)}
                className={`px-3 py-2 rounded-xl text-xs font-bold ${
                  radiusKm === opt.value
                    ? 'bg-[#12122B] text-white'
                    : 'bg-white border border-[#E5E7EB] text-[#4B5563]'
                }`}
              >
                {opt.label}
              </button>
            ))}
          </div>
        </div>

        {loading ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {[1, 2, 3].map((i) => (
              <div key={i} className="app-card space-y-2">
                <div className="skeleton h-12 w-12 rounded-xl" />
                <div className="skeleton h-4 w-3/4" />
                <div className="skeleton h-3 w-1/2" />
              </div>
            ))}
          </div>
        ) : quotaError ? (
          <div className="flash-error">⏳ {quotaError}</div>
        ) : filtered.length === 0 ? (
          <div className="app-card text-center py-12">
            <span className="text-4xl block mb-2">{meta.icon}</span>
            <p className="text-sm font-bold text-[#111827]">
              No {meta.shortLabel} businesses found within {radiusKm} km
            </p>
            <Link href="/categories" className="text-xs font-bold text-[#F0632E] mt-2 inline-block">
              Browse All Categories →
            </Link>
          </div>
        ) : (
          <>
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
              {filtered.slice(0, visibleCount).map((biz) => {
                const rating = Number(biz.data.rating ?? biz.data.ratingAvg ?? 0);
                return (
                  <Link
                    key={biz.id}
                    href={`/business/${biz.id}`}
                    className="app-card hover:border-[#F0632E] hover:shadow-md transition-all flex flex-col justify-between"
                  >
                    <div className="flex items-start gap-3">
                      <div className="navy-icon-tile text-2xl">{getBusinessEmoji(biz.data)}</div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center justify-between gap-1">
                          <span className="pill-badge !text-[9px]">
                            {biz.data.category || meta.shortLabel}
                          </span>
                          {rating > 0 && (
                            <span className="text-xs font-black text-[#D4AF37]">
                              ★ {rating.toFixed(1)}
                            </span>
                          )}
                        </div>
                        <h3 className="font-black text-sm text-[#111827] mt-1 truncate">
                          {biz.data.name}
                        </h3>
                        <p className="text-xs text-[#6B7280] truncate mt-0.5">
                          {biz.data.address || biz.data.locality || 'Chennai, Tamil Nadu'}
                        </p>
                      </div>
                    </div>
                    <div className="mt-3 pt-2 border-t border-[#F3F4F6] flex items-center justify-between text-xs font-bold">
                      <span className="text-[#F0632E]">
                        📍{' '}
                        {biz.distanceKm < 1
                          ? `${Math.round(biz.distanceKm * 1000)} m`
                          : `${biz.distanceKm.toFixed(2)} km`}
                      </span>
                      <span className="text-[#12122B]">View Storefront →</span>
                    </div>
                  </Link>
                );
              })}
            </div>
            {visibleCount < filtered.length && (
              <div className="text-center pt-4">
                <button
                  onClick={() => setVisibleCount((c) => c + 48)}
                  className="px-6 py-3 rounded-2xl bg-white border border-[#E5E7EB] text-xs font-black text-[#12122B]"
                >
                  Load More ({(filtered.length - visibleCount).toLocaleString()} remaining)
                </button>
              </div>
            )}
          </>
        )}
      </main>

      <Footer />
      <BottomNav />
    </div>
  );
}
