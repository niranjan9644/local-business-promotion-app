// src/app/explore/page.tsx
'use client';

import React, { useEffect, useState, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import dynamic from 'next/dynamic';
import { queryNearbyBusinesses, GeoResult, CHENNAI_CENTER } from '@/lib/geo';
import { CATEGORIES, matchesCategory, getBusinessEmoji } from '@/lib/categories';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

const LeafletMap = dynamic(() => import('@/components/LeafletExploreMap'), {
  ssr: false,
  loading: () => (
    <div className="flex items-center justify-center h-full bg-[#EAF0ED]">
      <div className="text-center">
        <div className="text-4xl mb-2 animate-bounce">🗺️</div>
        <p className="text-sm font-bold text-[#111827]">Loading Explore Map…</p>
      </div>
    </div>
  ),
});

export default function ExplorePage() {
  const router = useRouter();
  const [userCoords, setUserCoords] = useState<{ lat: number; lng: number }>({
    lat: CHENNAI_CENTER.lat,
    lng: CHENNAI_CENTER.lng,
  });
  const [radiusKm, setRadiusKm] = useState<number>(60);
  const [businesses, setBusinesses] = useState<GeoResult[]>([]);
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedBizId, setSelectedBizId] = useState<string | null>(null);
  const [visibleListCount, setVisibleListCount] = useState(40);
  const [loading, setLoading] = useState(true);
  const [quotaError, setQuotaError] = useState<string | null>(null);

  const loadForCoords = useCallback((lat: number, lng: number, radius: number) => {
    setUserCoords({ lat, lng });
    setLoading(true);
    setQuotaError(null);
    queryNearbyBusinesses(lat, lng, radius, 100)
      .then((results) => {
        setBusinesses(results);
        setLoading(false);
      })
      .catch((err) => {
        console.error('[Explore Map Error]:', err);
        setBusinesses([]);
        if (err?.name === 'FirestoreQuotaError') {
          setQuotaError(
            'Firestore daily Spark read quota (50k/day) is currently exhausted. Resets midnight PT or on Blaze plan.'
          );
        } else {
          setQuotaError('Could not load nearby businesses from Firestore.');
        }
        setLoading(false);
      });
  }, []);

  useEffect(() => {
    const syncAndLoad = () => {
      const saved = localStorage.getItem('lb_location');
      if (saved) {
        try {
          const p = JSON.parse(saved);
          if (typeof p.lat === 'number' && typeof p.lng === 'number') {
            loadForCoords(p.lat, p.lng, radiusKm);
            return true;
          }
        } catch (_) {}
      }
      return false;
    };

    if (!syncAndLoad()) {
      loadForCoords(CHENNAI_CENTER.lat, CHENNAI_CENTER.lng, radiusKm);
    }

    window.addEventListener('lb-location-changed', syncAndLoad);
    return () => window.removeEventListener('lb-location-changed', syncAndLoad);
  }, [loadForCoords, radiusKm]);

  const filteredBusinesses = businesses.filter((biz) => {
    const matchesCat = matchesCategory(biz.data.category, biz.data.name, selectedCategory);
    const q = searchQuery.toLowerCase().trim();
    const matchesSearch =
      !q ||
      (biz.data.name || '').toLowerCase().includes(q) ||
      (biz.data.address || '').toLowerCase().includes(q);
    return matchesCat && matchesSearch;
  });

  const handleSelectBiz = useCallback(
    (bizId: string) => router.push(`/business/${bizId}`),
    [router]
  );
  const handleDirections = useCallback(
    (bizId: string) => router.push(`/directions/${bizId}`),
    [router]
  );

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav md:pb-0">
      <Navbar />

      <div className="flex-1 flex flex-col lg:flex-row lg:h-[calc(100vh-64px)] overflow-hidden">
        <aside className="w-full lg:w-[420px] flex flex-col bg-white border-r border-[#E5E7EB] z-10 lg:h-full">
          <div className="p-4 border-b border-[#F3F4F6] space-y-3 bg-white">
            <div className="flex items-center justify-between">
              <div>
                <h1 className="font-black text-lg text-[#111827]">Interactive Explore Map</h1>
                <p className="text-xs text-[#6B7280]">
                  {filteredBusinesses.length.toLocaleString()} businesses within {radiusKm} km
                </p>
              </div>
              <button
                onClick={() => {
                  localStorage.setItem('lb_location', JSON.stringify(CHENNAI_CENTER));
                  setRadiusKm(60);
                  loadForCoords(CHENNAI_CENTER.lat, CHENNAI_CENTER.lng, 60);
                }}
                className="text-xs font-bold text-[#F0632E] hover:underline"
              >
                All Chennai
              </button>
            </div>

            <div className="relative">
              <input
                type="text"
                placeholder="Filter businesses by name or street…"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="w-full pl-9 pr-3 py-2 rounded-xl bg-[#F9FAFB] border border-[#E5E7EB] text-xs text-[#111827] focus:outline-none focus:border-[#F0632E]"
              />
              <span className="absolute left-3 top-2.5 text-xs text-[#9CA3AF]">🔍</span>
            </div>

            <div className="flex gap-1.5 overflow-x-auto pb-1 no-scrollbar">
              {[15, 30, 60].map((r) => (
                <button
                  key={r}
                  onClick={() => setRadiusKm(r)}
                  className={`px-2.5 py-1 rounded-full text-[11px] font-bold whitespace-nowrap ${
                    radiusKm === r
                      ? 'bg-[#F0632E] text-white'
                      : 'bg-[#F3F4F6] text-[#4B5563]'
                  }`}
                >
                  {r >= 60 ? 'All (50+ km)' : `${r} km`}
                </button>
              ))}
            </div>

            <div className="flex gap-1.5 overflow-x-auto pb-1 no-scrollbar">
              {CATEGORIES.map((c) => (
                <button
                  key={c.id}
                  onClick={() => setSelectedCategory(c.slug)}
                  className={`px-3 py-1 rounded-full text-xs font-bold whitespace-nowrap transition-colors ${
                    selectedCategory === c.slug
                      ? 'bg-[#12122B] text-white'
                      : 'bg-[#F3F4F6] text-[#4B5563] hover:bg-[#E5E7EB]'
                  }`}
                >
                  {c.icon} {c.shortLabel}
                </button>
              ))}
            </div>
          </div>

          <div className="flex-1 overflow-y-auto p-4 space-y-3 hidden lg:block">
            {loading ? (
              <div className="space-y-3">
                {[1, 2, 3, 4].map((n) => (
                  <div key={n} className="app-card space-y-2">
                    <div className="skeleton h-4 w-2/3" />
                    <div className="skeleton h-3 w-1/2" />
                  </div>
                ))}
              </div>
            ) : quotaError ? (
              <div className="p-4 rounded-2xl bg-[#FEF2F2] border border-[#FECACA] text-[#991B1B] text-xs font-semibold space-y-1">
                <p className="font-black">⏳ Firestore Quota Reached</p>
                <p>{quotaError}</p>
              </div>
            ) : filteredBusinesses.length === 0 ? (
              <div className="text-center py-12 text-[#6B7280]">
                <span className="text-3xl block mb-2">📍</span>
                <p className="text-xs font-bold">No nearby businesses match this filter.</p>
              </div>
            ) : (
              <>
                {filteredBusinesses.slice(0, visibleListCount).map((biz) => {
                  const rating = Number(biz.data.rating ?? biz.data.ratingAvg ?? 0);
                  return (
                    <div
                      key={biz.id}
                      onClick={() => setSelectedBizId(biz.id)}
                      className={`p-3.5 rounded-2xl border transition-all cursor-pointer ${
                        selectedBizId === biz.id
                          ? 'border-[#F0632E] bg-[#FFF8F5] shadow-md'
                          : 'border-[#E5E7EB] hover:border-gray-300 bg-white shadow-sm'
                      }`}
                    >
                      <div className="flex items-start gap-3">
                        <div className="navy-icon-tile text-xl flex-shrink-0">
                          {getBusinessEmoji(biz.data)}
                        </div>
                        <div className="flex-1 min-w-0">
                          <div className="flex items-center justify-between gap-1">
                            <span className="pill-badge !text-[9px]">
                              {biz.data.category || 'Store'}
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
                          <div className="flex items-center justify-between mt-2 pt-2 border-t border-[#F3F4F6]">
                            <span className="text-[11px] font-bold text-[#F0632E]">
                              📍{' '}
                              {biz.distanceKm < 1
                                ? `${Math.round(biz.distanceKm * 1000)} m`
                                : `${biz.distanceKm.toFixed(2)} km`}
                            </span>
                            <div className="flex items-center gap-2">
                              <button
                                onClick={(e) => {
                                  e.stopPropagation();
                                  router.push(`/directions/${biz.id}`);
                                }}
                                className="px-2.5 py-1 rounded-lg bg-[#12122B] text-white text-[10px] font-bold"
                              >
                                Directions 🗺️
                              </button>
                              <Link
                                href={`/business/${biz.id}`}
                                className="px-2.5 py-1 rounded-lg bg-[#F0632E] text-white text-[10px] font-bold"
                              >
                                Store →
                              </Link>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  );
                })}
                {visibleListCount < filteredBusinesses.length && (
                  <button
                    onClick={() => setVisibleListCount((c) => c + 60)}
                    className="w-full py-2.5 rounded-xl bg-[#F3F4F6] text-xs font-black text-[#12122B]"
                  >
                    Load More ({(filteredBusinesses.length - visibleListCount).toLocaleString()} left)
                  </button>
                )}
              </>
            )}
          </div>
        </aside>

        <main className="flex-1 relative h-[480px] lg:h-full">
          <LeafletMap
            center={userCoords}
            businesses={filteredBusinesses}
            selectedBizId={selectedBizId}
            onBusinessSelect={handleSelectBiz}
            onDirections={handleDirections}
          />
        </main>
      </div>

      <BottomNav />
    </div>
  );
}
