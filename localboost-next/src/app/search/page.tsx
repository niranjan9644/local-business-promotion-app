// src/app/search/page.tsx
'use client';

import React, { useState, useEffect, Suspense } from 'react';
import { useSearchParams } from 'next/navigation';
import Link from 'next/link';
import { collection, getDocs, query, limit } from 'firebase/firestore';
import { auth, db } from '@/lib/firebase';
import { CATEGORIES, matchesCategory, getBusinessEmoji } from '@/lib/categories';
import { queryNearbyBusinesses, GeoResult, CHENNAI_CENTER } from '@/lib/geo';
import Navbar from '@/components/Navbar';
import Footer from '@/components/Footer';
import BottomNav from '@/components/BottomNav';

function SearchContent() {
  const searchParams = useSearchParams();
  const initialQuery = searchParams.get('q') || '';

  const [searchQuery, setSearchQuery] = useState(initialQuery);
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [minRating, setMinRating] = useState(0);
  const [radiusKm, setRadiusKm] = useState(60);
  const [sortBy, setSortBy] = useState<'distance' | 'rating'>('distance');
  const [visibleCount, setVisibleCount] = useState(36);

  const [businesses, setBusinesses] = useState<GeoResult[]>([]);
  const [offers, setOffers] = useState<any[]>([]);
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

    const loadOffers = async () => {
      try {
        const res = await fetch('/api/offers');
        if (res.ok) {
          const data = await res.json();
          return data.offers || [];
        }
      } catch (_) {}
      if (auth.currentUser) {
        try {
          const offerSnap = await getDocs(query(collection(db, 'offers'), limit(60)));
          return offerSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
        } catch (_) {}
      }
      return [];
    };

    setLoading(true);
    setQuotaError(null);
    Promise.all([
      queryNearbyBusinesses(lat, lng, radiusKm, 100).catch((err) => {
        if (err?.name === 'FirestoreQuotaError') {
          setQuotaError(
            'Firestore daily read quota (Spark 50,000 reads/day) is currently exhausted. Live search results will load once quota resets at midnight PT or on Blaze plan.'
          );
        }
        return [] as GeoResult[];
      }),
      loadOffers(),
    ])
      .then(([bizList, offerList]) => {
        setBusinesses(bizList);
        setOffers(offerList);
      })
      .catch((err) => console.error('[Search Load Error]:', err))
      .finally(() => setLoading(false));
  }, [radiusKm]);

  const q = searchQuery.toLowerCase().trim();

  const matchingBiz = businesses
    .filter((b) => {
      const matchesCat = matchesCategory(b.data.category, b.data.name, selectedCategory);
      const rating = Number(b.data.rating ?? b.data.ratingAvg ?? 0);
      const matchesRat = minRating === 0 || rating >= minRating;
      const matchesQ =
        !q ||
        (b.data.name || '').toLowerCase().includes(q) ||
        (b.data.category || '').toLowerCase().includes(q) ||
        (b.data.address || '').toLowerCase().includes(q);
      return matchesCat && matchesRat && matchesQ;
    })
    .sort((a, b) => {
      if (sortBy === 'rating') {
        return (
          Number(b.data.rating ?? b.data.ratingAvg ?? 0) -
          Number(a.data.rating ?? a.data.ratingAvg ?? 0)
        );
      }
      return a.distanceKm - b.distanceKm;
    });

  const matchingOffers = offers.filter((o) => {
    const matchesCat = matchesCategory(
      o.category || o.businessCategory,
      o.businessName,
      selectedCategory
    );
    const matchesQ =
      !q ||
      o.title?.toLowerCase().includes(q) ||
      o.businessName?.toLowerCase().includes(q) ||
      o.discountText?.toLowerCase().includes(q);
    return matchesCat && matchesQ;
  });

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav md:pb-0">
      <Navbar />

      <div className="navy-header py-8 px-4 sm:px-6 lg:px-8">
        <div className="max-w-5xl mx-auto space-y-4">
          <h1 className="text-2xl sm:text-3xl font-black text-white">Search &amp; Filter Results</h1>
          <div className="relative">
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search stores, coffee, pizza, pharmacy, salon deals…"
              autoFocus
              className="w-full px-5 py-3.5 pl-11 rounded-2xl bg-white/15 border border-white/25 text-white placeholder-white/75 text-sm outline-none focus:bg-white/20 focus:border-[#F0632E]"
            />
            <span className="absolute left-4 top-4 text-white/50 text-sm">🔍</span>
            {searchQuery && (
              <button
                onClick={() => setSearchQuery('')}
                className="absolute right-4 top-3 text-white/70 hover:text-white text-xs px-2.5 py-1 rounded-lg bg-white/10"
              >
                Clear
              </button>
            )}
          </div>

          <div className="flex flex-wrap items-center gap-2 pt-1">
            {CATEGORIES.map((c) => (
              <button
                key={c.id}
                onClick={() => setSelectedCategory(c.slug)}
                className={`px-3 py-1 rounded-full text-xs font-bold transition-colors ${
                  selectedCategory === c.slug
                    ? 'bg-[#F0632E] text-white'
                    : 'bg-white/10 text-white/80 hover:bg-white/20'
                }`}
              >
                {c.icon} {c.shortLabel}
              </button>
            ))}

            <select
              value={radiusKm}
              onChange={(e) => setRadiusKm(Number(e.target.value))}
              className="ml-auto px-3 py-1.5 rounded-xl bg-white/10 border border-white/20 text-xs text-white font-bold outline-none"
            >
              <option value={15} className="text-[#111827]">Within 15 km</option>
              <option value={30} className="text-[#111827]">Within 30 km</option>
              <option value={60} className="text-[#111827]">All Chennai (50+ km)</option>
            </select>

            <select
              value={minRating}
              onChange={(e) => setMinRating(Number(e.target.value))}
              className="px-3 py-1.5 rounded-xl bg-white/10 border border-white/20 text-xs text-white font-bold outline-none"
            >
              <option value={0} className="text-[#111827]">Any Rating</option>
              <option value={4} className="text-[#111827]">★ 4.0+</option>
              <option value={4.5} className="text-[#111827]">★ 4.5+</option>
            </select>

            <select
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value as 'distance' | 'rating')}
              className="px-3 py-1.5 rounded-xl bg-white/10 border border-white/20 text-xs text-white font-bold outline-none"
            >
              <option value="distance" className="text-[#111827]">Sort: Nearest</option>
              <option value="rating" className="text-[#111827]">Sort: Top Rated</option>
            </select>
          </div>
        </div>
      </div>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex-1 w-full space-y-8">
        {quotaError && <div className="flash-error">⏳ {quotaError}</div>}
        {loading ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {[1, 2, 3, 4, 5, 6].map((n) => (
              <div key={n} className="app-card space-y-3">
                <div className="skeleton h-12 w-12 rounded-xl" />
                <div className="skeleton h-4 w-3/4" />
                <div className="skeleton h-3 w-1/2" />
              </div>
            ))}
          </div>
        ) : (
          <>
            {matchingOffers.length > 0 && (
              <section>
                <h2 className="text-base font-black text-[#111827] uppercase tracking-wider mb-3">
                  🔥 Flash Deals ({matchingOffers.length})
                </h2>
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                  {matchingOffers.map((o) => (
                    <Link key={o.id} href={`/deals/${o.id}`} className="block group">
                      <div className="app-card flex items-center gap-3.5 hover:border-[#F0632E] transition-all">
                        <div className="navy-icon-tile text-2xl flex-shrink-0">
                          {o.imageEmoji || getBusinessEmoji(o)}
                        </div>
                        <div className="flex-1 min-w-0">
                          <span className="pill-badge !text-[9px]">{o.category || 'DEAL'}</span>
                          <h3 className="font-black text-sm text-[#111827] mt-0.5 truncate">
                            {o.businessName}
                          </h3>
                          <p className="text-xs font-black text-[#F0632E] mt-0.5">
                            {o.discountText || o.title}
                          </p>
                        </div>
                        <span className="text-[#D1D5DB] text-lg">›</span>
                      </div>
                    </Link>
                  ))}
                </div>
              </section>
            )}

            <section>
              <h2 className="text-base font-black text-[#111827] uppercase tracking-wider mb-3">
                📍 Businesses ({matchingBiz.length.toLocaleString()})
              </h2>
              {matchingBiz.length === 0 ? (
                <div className="app-card text-center py-12 bg-white">
                  <span className="text-4xl block mb-2">🔍</span>
                  <p className="text-sm font-bold text-[#111827]">No matching businesses found</p>
                </div>
              ) : (
                <>
                  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                    {matchingBiz.slice(0, visibleCount).map((b) => {
                      const rating = Number(b.data.rating ?? b.data.ratingAvg ?? 0);
                      return (
                        <Link key={b.id} href={`/business/${b.id}`} className="block group">
                          <div className="app-card flex items-start gap-3.5 hover:border-[#F0632E] transition-all">
                            <div className="navy-icon-tile text-2xl flex-shrink-0">
                              {getBusinessEmoji(b.data)}
                            </div>
                            <div className="flex-1 min-w-0">
                              <div className="flex items-center justify-between gap-1">
                                <span className="pill-badge !text-[9px]">
                                  {b.data.category || 'Local'}
                                </span>
                                {rating > 0 && (
                                  <span className="text-xs font-black text-[#D4AF37]">
                                    ★ {rating.toFixed(1)}
                                  </span>
                                )}
                              </div>
                              <h3 className="font-black text-sm text-[#111827] mt-1 truncate">
                                {b.data.name}
                              </h3>
                              <p className="text-xs text-[#6B7280] truncate mt-0.5">
                                {b.data.address || b.data.locality || 'Chennai, Tamil Nadu'}
                              </p>
                              <p className="text-[11px] font-bold text-[#F0632E] mt-1">
                                📍 {b.distanceKm.toFixed(2)} km away
                              </p>
                            </div>
                          </div>
                        </Link>
                      );
                    })}
                  </div>
                  {visibleCount < matchingBiz.length && (
                    <div className="text-center pt-6">
                      <button
                        onClick={() => setVisibleCount((c) => c + 48)}
                        className="px-6 py-3 rounded-2xl bg-white border border-[#E5E7EB] text-xs font-black text-[#12122B]"
                      >
                        Load More ({(matchingBiz.length - visibleCount).toLocaleString()} remaining)
                      </button>
                    </div>
                  )}
                </>
              )}
            </section>
          </>
        )}
      </main>

      <Footer />
      <BottomNav />
    </div>
  );
}

export default function SearchPage() {
  return (
    <Suspense
      fallback={
        <div className="min-h-screen bg-[#FBF7F0] flex items-center justify-center">
          <div className="skeleton w-64 h-12 rounded-2xl" />
        </div>
      }
    >
      <SearchContent />
    </Suspense>
  );
}
