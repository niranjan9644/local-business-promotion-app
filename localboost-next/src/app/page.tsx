// src/app/page.tsx
'use client';

import React, { useEffect, useState, useRef, useCallback } from 'react';
import Link from 'next/link';
import { collection, query, limit, onSnapshot, Timestamp } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import {
  queryNearbyBusinesses,
  reverseGeocode,
  GeoResult,
  CHENNAI_CENTER,
} from '@/lib/geo';
import { CATEGORIES, matchesCategory, getBusinessEmoji } from '@/lib/categories';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import Footer from '@/components/Footer';
import BottomNav from '@/components/BottomNav';

interface Offer {
  id: string;
  title: string;
  businessName: string;
  businessId: string;
  category: string;
  discountText: string;
  promoCode?: string;
  expiresAt: Timestamp | any;
  imageEmoji: string;
}

function getExpiryMillis(exp: any): number {
  if (!exp) return Infinity;
  if (typeof exp.toMillis === 'function') return exp.toMillis();
  if (typeof exp.toDate === 'function') return exp.toDate().getTime();
  if (exp.seconds) return exp.seconds * 1000;
  if (exp instanceof Date) return exp.getTime();
  if (typeof exp === 'number') return exp;
  if (typeof exp === 'string') {
    const t = Date.parse(exp);
    if (!isNaN(t)) return t;
  }
  return Infinity;
}

function CountdownChip({ expiresAt }: { expiresAt: any }) {
  const [remaining, setRemaining] = useState('');
  useEffect(() => {
    const calc = () => {
      const expMs = getExpiryMillis(expiresAt);
      if (expMs === Infinity) {
        setRemaining('Active Deal');
        return;
      }
      const diffMs = expMs - Date.now();
      if (diffMs <= 0) {
        setRemaining('Expired');
        return;
      }
      const h = Math.floor(diffMs / 3600000);
      const m = Math.floor((diffMs % 3600000) / 60000);
      setRemaining(h > 0 ? `${h}h ${m}m left` : `${m}m left`);
    };
    calc();
    const id = setInterval(calc, 60000);
    return () => clearInterval(id);
  }, [expiresAt]);
  return <span className="countdown-chip-light">⏰ {remaining}</span>;
}

function SkeletonCard() {
  return (
    <div className="app-card">
      <div className="flex gap-3 items-center">
        <div className="skeleton w-12 h-12 rounded-xl flex-shrink-0" />
        <div className="flex-1 space-y-2">
          <div className="skeleton h-3 w-20 rounded" />
          <div className="skeleton h-4 w-36 rounded" />
          <div className="skeleton h-3 w-24 rounded" />
        </div>
      </div>
    </div>
  );
}

const RADIUS_OPTIONS = [
  { label: '5 km', value: 5 },
  { label: '15 km', value: 15 },
  { label: '30 km', value: 30 },
  { label: '50+ km', value: 60 },
];

export default function HomePage() {
  const { user, profile } = useAuth();

  const [locationName, setLocationName] = useState(CHENNAI_CENTER.address);
  const [userCoords, setUserCoords] = useState<{ lat: number; lng: number }>({
    lat: CHENNAI_CENTER.lat,
    lng: CHENNAI_CENTER.lng,
  });

  const [activeCategory, setActiveCategory] = useState('all');
  // Default 60 km so all Chennai businesses (including >15 km) show immediately
  const [maxDistanceKm, setMaxDistanceKm] = useState<number>(60);
  const [minRating, setMinRating] = useState<number>(0);
  const [searchQuery, setSearchQuery] = useState('');

  const [nearbyBiz, setNearbyBiz] = useState<GeoResult[]>([]);
  const [visibleBizCount, setVisibleBizCount] = useState(24);
  const [offers, setOffers] = useState<Offer[]>([]);
  const [loadingBiz, setLoadingBiz] = useState(true);
  const [loadingOffers, setLoadingOffers] = useState(true);
  const [fetchError, setFetchError] = useState<string | null>(null);

  const watchIdRef = useRef<number | null>(null);
  const gpsAttemptedRef = useRef(false);

  const selectChennaiCenter = useCallback(() => {
    setUserCoords({ lat: CHENNAI_CENTER.lat, lng: CHENNAI_CENTER.lng });
    setLocationName(CHENNAI_CENTER.address);
    setMaxDistanceKm(60);
    localStorage.setItem('lb_location', JSON.stringify(CHENNAI_CENTER));
    window.dispatchEvent(new Event('lb-location-changed'));
  }, []);

  const requestLiveGPS = useCallback(() => {
    if (!('geolocation' in navigator)) return;

    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        const coords = { lat: pos.coords.latitude, lng: pos.coords.longitude };
        setUserCoords(coords);
        const addr = await reverseGeocode(coords.lat, coords.lng);
        setLocationName(addr);
        localStorage.setItem(
          'lb_location',
          JSON.stringify({ lat: coords.lat, lng: coords.lng, address: addr })
        );
        window.dispatchEvent(new Event('lb-location-changed'));

        if (watchIdRef.current !== null) {
          navigator.geolocation.clearWatch(watchIdRef.current);
        }
        watchIdRef.current = navigator.geolocation.watchPosition(
          (wPos) => {
            setUserCoords((prev) => {
              const movedLat = Math.abs(prev.lat - wPos.coords.latitude);
              const movedLng = Math.abs(prev.lng - wPos.coords.longitude);
              if (movedLat > 0.002 || movedLng > 0.002) {
                return { lat: wPos.coords.latitude, lng: wPos.coords.longitude };
              }
              return prev;
            });
          },
          () => {},
          { enableHighAccuracy: true, timeout: 15000, maximumAge: 10000 }
        );
      },
      () => {
        // Keep Chennai default if browser blocks GPS
      },
      { enableHighAccuracy: true, timeout: 8000, maximumAge: 30000 }
    );
  }, []);

  useEffect(() => {
    const syncSaved = () => {
      const saved = localStorage.getItem('lb_location');
      if (saved) {
        try {
          const parsed = JSON.parse(saved);
          if (typeof parsed.lat === 'number' && typeof parsed.lng === 'number') {
            setUserCoords({ lat: parsed.lat, lng: parsed.lng });
            setLocationName(parsed.address || CHENNAI_CENTER.address);
            return true;
          }
        } catch (_) {}
      }
      return false;
    };

    if (!syncSaved() && !gpsAttemptedRef.current) {
      gpsAttemptedRef.current = true;
      requestLiveGPS();
    }

    window.addEventListener('lb-location-changed', syncSaved);
    return () => {
      window.removeEventListener('lb-location-changed', syncSaved);
      if (watchIdRef.current !== null && 'geolocation' in navigator) {
        navigator.geolocation.clearWatch(watchIdRef.current);
      }
    };
  }, [requestLiveGPS]);

  // Query nearby businesses (including >15 km when maxDistanceKm >= 30)
  useEffect(() => {
    setLoadingBiz(true);
    setFetchError(null);
    setVisibleBizCount(24);

    queryNearbyBusinesses(userCoords.lat, userCoords.lng, maxDistanceKm, 100)
      .then((results) => {
        setNearbyBiz(results);
        setLoadingBiz(false);
      })
      .catch((err) => {
        console.error('[Firestore Nearby Query Error]:', err);
        setNearbyBiz([]);
        if (err?.name === 'FirestoreQuotaError') {
          setFetchError(
            'Firebase Firestore daily read quota (Spark 50,000 reads/day) is currently exhausted. Live businesses will return automatically after daily quota reset at midnight Pacific Time, or immediately if the project is upgraded to Blaze / connected to the Firebase Emulator.'
          );
        } else {
          setFetchError('Could not load nearby businesses. Please try again.');
        }
        setLoadingBiz(false);
      });
  }, [userCoords, maxDistanceKm, user]);

  // Load live offers from Firestore (with /api/offers fallback for guest visitors)
  useEffect(() => {
    const now = Date.now();
    const mapRawOffer = (id: string, raw: any): Offer => ({
      id,
      title: raw.title || 'Flash Deal',
      businessName: raw.businessName || raw.name || 'Local Store',
      businessId: raw.businessId || '',
      category: raw.category || raw.businessCategory || 'Food',
      discountText:
        raw.discountText ||
        (raw.value ? `${raw.value}% OFF` : raw.discount ? `${raw.discount}% OFF` : raw.title || 'Deal'),
      promoCode: raw.promoCode,
      expiresAt: raw.expiresAt || raw.endAt,
      imageEmoji: raw.imageEmoji || raw.businessIcon || getBusinessEmoji(raw),
    });

    const loadFallbackOffers = () => {
      fetch('/api/offers')
        .then((r) => (r.ok ? r.json() : { offers: [] }))
        .then((data) => {
          const items = (data.offers || [])
            .map((o: any) => mapRawOffer(o.id, o))
            .filter((o: Offer) => getExpiryMillis(o.expiresAt) > now)
            .sort((a: Offer, b: Offer) => getExpiryMillis(a.expiresAt) - getExpiryMillis(b.expiresAt))
            .slice(0, 12);
          setOffers(items);
          setLoadingOffers(false);
        })
        .catch(() => setLoadingOffers(false));
    };

    if (!user) {
      loadFallbackOffers();
      return;
    }

    const q = query(collection(db, 'offers'), limit(50));
    setLoadingOffers(true);
    const unsub = onSnapshot(
      q,
      (snap) => {
        const items: Offer[] = snap.docs
          .map((d) => mapRawOffer(d.id, d.data()))
          .filter((o) => getExpiryMillis(o.expiresAt) > now)
          .sort((a, b) => getExpiryMillis(a.expiresAt) - getExpiryMillis(b.expiresAt))
          .slice(0, 12);
        setOffers(items);
        setLoadingOffers(false);
      },
      () => loadFallbackOffers()
    );

    return () => unsub();
  }, [user]);

  const filteredOffers = offers.filter((o) => {
    const matchesCat = matchesCategory(o.category, o.businessName, activeCategory);
    const q = searchQuery.toLowerCase().trim();
    const matchesSearch =
      !q ||
      o.businessName.toLowerCase().includes(q) ||
      o.title.toLowerCase().includes(q) ||
      o.discountText.toLowerCase().includes(q);
    return matchesCat && matchesSearch;
  });

  const filteredBiz = nearbyBiz.filter((b) => {
    const matchesCat = matchesCategory(b.data.category, b.data.name, activeCategory);
    const rating = Number(b.data.rating ?? b.data.ratingAvg ?? 0);
    const matchesRat = minRating === 0 || rating >= minRating;
    const q = searchQuery.toLowerCase().trim();
    const matchesSearch =
      !q ||
      (b.data.name || '').toLowerCase().includes(q) ||
      (b.data.address || '').toLowerCase().includes(q) ||
      (b.data.category || '').toLowerCase().includes(q);
    return matchesCat && matchesRat && matchesSearch;
  });

  const above15Count = filteredBiz.filter((b) => b.distanceKm > 15).length;
  const firstName = profile?.firstName || user?.displayName?.split(' ')[0] || '';

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav md:pb-0">
      <Navbar />

      <section className="navy-header pt-5 pb-8 px-4 sm:px-6 lg:px-8">
        <div className="max-w-7xl mx-auto">
          <div className="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-6">
            <div className="space-y-3 max-w-2xl">
              <div className="flex flex-wrap items-center gap-2">
                <Link
                  href="/location/set"
                  className="inline-flex items-center gap-2 py-1 pr-3 rounded-xl hover:bg-white/10 transition-colors"
                >
                  <span className="text-base">📍</span>
                  <div className="flex flex-col leading-tight">
                    <span className="text-[10px] text-white/75 font-bold tracking-wider uppercase">
                      Your location
                    </span>
                    <span className="text-[13px] font-bold text-white max-w-[240px] sm:max-w-md truncate">
                      {locationName}
                    </span>
                  </div>
                  <span className="text-white/60 text-xs ml-1">▾</span>
                </Link>

                <button
                  onClick={selectChennaiCenter}
                  className="px-2.5 py-1 rounded-full bg-white/10 hover:bg-white/20 text-[11px] font-bold text-white/90"
                >
                  🌊 All Chennai
                </button>
              </div>

              <h1 className="text-2xl sm:text-4xl font-black tracking-tight leading-tight text-white">
                Find local gems{firstName ? `, ${firstName}` : ''}
                <br />
                nearby 👋
              </h1>

              <div className="pt-1 relative max-w-xl">
                <div className="relative flex items-center rounded-2xl overflow-hidden bg-white/10 border border-white/20 focus-within:border-[#F0632E] transition-all">
                  <span className="pl-4 text-white/70 text-sm">🔍</span>
                  <input
                    type="text"
                    placeholder="Search cafes, restaurants, shops, services…"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    className="w-full py-3 pl-3 pr-24 bg-transparent text-white placeholder-white/70 text-sm focus:outline-none"
                  />
                  {searchQuery && (
                    <button
                      onClick={() => setSearchQuery('')}
                      className="text-white/70 hover:text-white text-xs px-3 font-bold"
                    >
                      Clear
                    </button>
                  )}
                  <Link
                    href="/explore"
                    className="hidden sm:inline-flex mr-2 px-4 py-2 rounded-xl bg-[#F0632E] hover:bg-[#D8521F] text-white text-xs font-black transition-colors whitespace-nowrap"
                  >
                    Explore Map 🗺️
                  </Link>
                </div>
                {searchQuery.trim().length >= 1 && (
                  <div className="absolute left-0 right-0 top-full mt-1.5 bg-white rounded-2xl shadow-xl border border-[#E5E7EB] z-30 overflow-hidden max-h-72 overflow-y-auto">
                    {nearbyBiz
                      .filter((b) => {
                        const q = searchQuery.toLowerCase().trim();
                        return (
                          (b.data.name || '').toLowerCase().includes(q) ||
                          (b.data.category || '').toLowerCase().includes(q) ||
                          (b.data.address || '').toLowerCase().includes(q)
                        );
                      })
                      .slice(0, 6)
                      .map((b) => (
                        <Link
                          key={b.id}
                          href={`/business/${b.id}`}
                          className="flex items-center justify-between px-4 py-2.5 hover:bg-[#FFF5F0] border-b border-[#F3F4F6] text-left"
                        >
                          <div className="min-w-0 pr-3">
                            <p className="text-xs font-black text-[#111827] truncate">{b.data.name}</p>
                            <p className="text-[11px] text-[#6B7280] truncate">
                              {b.data.category || 'Local'} · {b.data.address || 'Chennai'}
                            </p>
                          </div>
                          <span className="text-[11px] font-bold text-[#F0632E] whitespace-nowrap">
                            {b.distanceKm < 1 ? `${Math.round(b.distanceKm * 1000)} m` : `${b.distanceKm.toFixed(1)} km`}
                          </span>
                        </Link>
                      ))}
                    <Link
                      href={`/search?q=${encodeURIComponent(searchQuery.trim())}`}
                      className="block px-4 py-2 text-xs font-black text-[#F0632E] bg-[#FBF7F0] hover:bg-[#FFF0E8]"
                    >
                      Search all results for &ldquo;{searchQuery.trim()}&rdquo; →
                    </Link>
                  </div>
                )}
              </div>
            </div>

            <div className="hidden lg:flex flex-col gap-3 w-80 bg-white/5 border border-white/10 rounded-3xl p-5">
              <div className="flex items-center justify-between border-b border-white/10 pb-2.5">
                <span className="text-xs font-bold text-white/70">📍 Active Radius ({maxDistanceKm} km)</span>
                <Link href="/location/set" className="text-xs font-black text-[#F0632E] hover:underline">
                  Change →
                </Link>
              </div>
              <p className="text-sm font-black text-white truncate">{locationName}</p>
              <div className="grid grid-cols-2 gap-3 pt-1">
                <div className="bg-white/10 rounded-2xl p-3 border border-white/10">
                  <span className="text-[10px] uppercase font-bold text-white/75 block">
                    Businesses Found
                  </span>
                  <span className="text-xl font-black text-[#D4AF37]">
                    {loadingBiz ? '…' : nearbyBiz.length.toLocaleString()}
                  </span>
                </div>
                <div className="bg-white/10 rounded-2xl p-3 border border-white/10">
                  <span className="text-[10px] uppercase font-bold text-white/75 block">
                    Live Deals
                  </span>
                  <span className="text-xl font-black text-[#10B981]">
                    {loadingOffers ? '…' : offers.length}
                  </span>
                </div>
              </div>
              <Link
                href="/merchant/dashboard"
                className="mt-1 block text-center py-2.5 rounded-xl bg-white/10 hover:bg-white/20 border border-white/15 text-xs font-bold text-white transition-colors"
              >
                💼 Open Merchant Console →
              </Link>
            </div>
          </div>
        </div>
      </section>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6 flex-1 w-full">
        {/* Category Pills + Mobile Radius Chips */}
        <div className="flex items-center gap-2 pb-3 overflow-x-auto no-scrollbar">
          {CATEGORIES.map((cat) => (
            <button
              key={cat.id}
              onClick={() => setActiveCategory(cat.slug)}
              className={`cat-pill ${activeCategory === cat.slug ? 'active' : ''}`}
            >
              {cat.icon} {cat.shortLabel}
            </button>
          ))}
          <Link
            href="/categories"
            className="px-3 py-2 text-xs font-bold text-[#F0632E] whitespace-nowrap hover:underline"
          >
            All Categories →
          </Link>
        </div>

        {/* Mobile Distance Radius Selector */}
        <div className="lg:hidden flex items-center gap-2 pb-4 overflow-x-auto no-scrollbar mb-2">
          <span className="text-[11px] font-bold text-[#6B7280] whitespace-nowrap">Radius:</span>
          {RADIUS_OPTIONS.map((opt) => (
            <button
              key={opt.value}
              onClick={() => setMaxDistanceKm(opt.value)}
              className={`px-3 py-1 rounded-full text-xs font-bold whitespace-nowrap ${
                maxDistanceKm === opt.value
                  ? 'bg-[#12122B] text-white'
                  : 'bg-white border border-[#E5E7EB] text-[#4B5563]'
              }`}
            >
              {opt.label}
            </button>
          ))}
        </div>

        <div className="flex flex-col lg:flex-row gap-8">
          {/* Desktop Sidebar */}
          <aside className="hidden lg:block w-68 flex-shrink-0 space-y-5">
            <div className="bg-white rounded-3xl p-5 border border-[#E5E7EB] shadow-sm sticky top-24 space-y-5">
              <div className="flex items-center justify-between border-b border-[#F3F4F6] pb-3">
                <h3 className="font-black text-xs text-[#111827] uppercase tracking-wider">
                  ⚙️ Filter &amp; Refine
                </h3>
                {(activeCategory !== 'all' || maxDistanceKm !== 60 || minRating > 0 || searchQuery) && (
                  <button
                    onClick={() => {
                      setActiveCategory('all');
                      setMaxDistanceKm(60);
                      setMinRating(0);
                      setSearchQuery('');
                    }}
                    className="text-xs font-bold text-[#F0632E] hover:underline"
                  >
                    Reset
                  </button>
                )}
              </div>

              <div>
                <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-wider mb-2">
                  Browse by Category
                </p>
                <div className="space-y-1">
                  {CATEGORIES.map((cat) => {
                    const count =
                      cat.slug === 'all'
                        ? nearbyBiz.length
                        : nearbyBiz.filter((b) =>
                            matchesCategory(b.data.category, b.data.name, cat.slug)
                          ).length;
                    const isSelected = activeCategory === cat.slug;
                    return (
                      <button
                        key={cat.id}
                        onClick={() => setActiveCategory(cat.slug)}
                        className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs font-bold transition-colors ${
                          isSelected
                            ? 'bg-[#F0632E] text-white'
                            : 'hover:bg-[#F9FAFB] text-[#374151]'
                        }`}
                      >
                        <span>
                          {cat.icon} {cat.label}
                        </span>
                        <span
                          className={`text-[10px] px-2 py-0.5 rounded-full ${
                            isSelected ? 'bg-white/20 text-white' : 'bg-[#F3F4F6] text-[#6B7280]'
                          }`}
                        >
                          {count}
                        </span>
                      </button>
                    );
                  })}
                </div>
              </div>

              <div className="pt-2 border-t border-[#F3F4F6]">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-[11px] font-black text-[#6B7280] uppercase tracking-wider">
                    Distance Radius
                  </span>
                  <span className="text-xs font-bold text-[#F0632E]">
                    {maxDistanceKm >= 60 ? 'All (50+ km)' : `${maxDistanceKm} km`}
                  </span>
                </div>
                <div className="grid grid-cols-2 gap-1.5">
                  {RADIUS_OPTIONS.map((opt) => (
                    <button
                      key={opt.value}
                      onClick={() => setMaxDistanceKm(opt.value)}
                      className={`py-1.5 rounded-lg text-xs font-bold transition-colors ${
                        maxDistanceKm === opt.value
                          ? 'bg-[#12122B] text-white'
                          : 'bg-[#F3F4F6] text-[#4B5563] hover:bg-[#E5E7EB]'
                      }`}
                    >
                      {opt.label}
                    </button>
                  ))}
                </div>
              </div>

              <div className="pt-2 border-t border-[#F3F4F6]">
                <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-wider mb-2">
                  Minimum Rating
                </p>
                <div className="space-y-1">
                  {[
                    { label: 'Any Rating', val: 0 },
                    { label: '★ 4.0 & Above', val: 4.0 },
                    { label: '★ 4.5 & Above', val: 4.5 },
                  ].map((r) => (
                    <button
                      key={r.val}
                      onClick={() => setMinRating(r.val)}
                      className={`w-full flex items-center justify-between px-3 py-1.5 rounded-xl text-xs font-bold transition-colors ${
                        minRating === r.val
                          ? 'bg-[#D4AF37]/15 text-[#927210] border border-[#D4AF37]/40'
                          : 'hover:bg-[#F9FAFB] text-[#4B5563]'
                      }`}
                    >
                      <span>{r.label}</span>
                      {minRating === r.val && <span>✓</span>}
                    </button>
                  ))}
                </div>
              </div>

              <div className="pt-2 border-t border-[#F3F4F6] space-y-2">
                <Link
                  href="/explore"
                  className="w-full flex items-center justify-center gap-2 py-2.5 rounded-2xl bg-[#12122B] text-white text-xs font-black hover:opacity-95"
                >
                  🗺️ Open Explore Map
                </Link>
              </div>
            </div>
          </aside>

          <div className="flex-1 space-y-8 min-w-0">
            {fetchError && (
              <div className="flash-error flex items-center justify-between">
                <span>⚠️ {fetchError}</span>
                <button onClick={selectChennaiCenter} className="underline font-bold text-xs">
                  Retry Chennai
                </button>
              </div>
            )}

            {/* Flash Deals Section */}
            <section>
              <div className="flex items-center justify-between mb-3">
                <div>
                  <h2 className="text-lg font-black text-[#111827] flex items-center gap-2">
                    <span>⚡</span> Flash Deals Near You
                  </h2>
                  <p className="text-xs text-[#6B7280]">Live promotions from Firestore /offers</p>
                </div>
                <Link href="/deals" className="text-xs font-bold text-[#F0632E] hover:underline">
                  View All Deals →
                </Link>
              </div>

              {loadingOffers ? (
                <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
                  <SkeletonCard />
                  <SkeletonCard />
                </div>
              ) : filteredOffers.length === 0 ? (
                <div className="app-card text-center py-8 bg-white">
                  <span className="text-3xl block mb-2">🏷️</span>
                  <p className="text-sm font-bold text-[#111827]">
                    No active flash deals right now
                  </p>
                </div>
              ) : (
                <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
                  {filteredOffers.slice(0, 6).map((offer) => (
                    <Link
                      key={offer.id}
                      href={`/deals/${offer.id}`}
                      className="block group focus:outline-none"
                    >
                      <div className="app-card bg-[#F0632E] text-white border-none h-full flex flex-col justify-between hover:bg-[#D8521F] transition-colors">
                        <div>
                          <div className="flex items-center justify-between gap-2">
                            <span className="bg-white/20 px-2 py-0.5 rounded-md text-[10px] font-black uppercase">
                              ⚡ FLASH DEAL
                            </span>
                            {offer.expiresAt && <CountdownChip expiresAt={offer.expiresAt} />}
                          </div>
                          <h3 className="mt-2.5 text-[17px] font-black line-clamp-1">
                            {offer.discountText}
                          </h3>
                          <p className="text-xs text-white/90 mt-0.5 line-clamp-1">
                            {offer.businessName}
                            {offer.promoCode ? ` · CODE: ${offer.promoCode}` : ''}
                          </p>
                        </div>
                        <div className="mt-3 pt-2 border-t border-white/15 flex items-center justify-between text-xs font-bold">
                          <span className="truncate mr-2">{offer.title}</span>
                          <span>Claim →</span>
                        </div>
                      </div>
                    </Link>
                  ))}
                </div>
              )}
            </section>

            {/* Nearby & All Chennai Businesses */}
            <section>
              <div className="flex items-center justify-between mb-3 flex-wrap gap-2">
                <div>
                  <h2 className="text-lg font-black text-[#111827] flex items-center gap-2 flex-wrap">
                    <span>📍</span> Businesses in {locationName.split(',')[0]}
                    {!loadingBiz && (
                      <span className="text-xs font-bold px-2.5 py-0.5 rounded-full bg-[#12122B]/10 text-[#12122B]">
                        {filteredBiz.length.toLocaleString()} total
                        {above15Count > 0 ? ` (${above15Count.toLocaleString()} above 15 km)` : ''}
                      </span>
                    )}
                  </h2>
                  <p className="text-xs text-[#6B7280]">
                    Sorted nearest-first up to {maxDistanceKm} km radius
                  </p>
                </div>
                <Link href="/explore" className="text-xs font-bold text-[#F0632E] hover:underline">
                  Explore Map →
                </Link>
              </div>

              <div id="nearby-businesses-list">
                {loadingBiz ? (
                  <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
                    <SkeletonCard />
                    <SkeletonCard />
                    <SkeletonCard />
                    <SkeletonCard />
                    <SkeletonCard />
                    <SkeletonCard />
                  </div>
                ) : filteredBiz.length === 0 ? (
                  <div className="app-card text-center py-10 space-y-3">
                    <span className="text-3xl block">{fetchError ? '⏳' : '📍'}</span>
                    <p className="text-sm font-bold text-[#111827]">
                      {fetchError
                        ? 'Firestore daily read quota temporarily reached'
                        : `No businesses found within ${maxDistanceKm} km of ${locationName}`}
                    </p>
                    {fetchError ? (
                      <p className="text-xs text-[#6B7280] max-w-md mx-auto">
                        Live data will load again once Firebase Firestore quota resets (midnight PT)
                        or after upgrading from the Spark free plan.
                      </p>
                    ) : (
                      <div className="flex justify-center gap-2">
                        <button
                          onClick={selectChennaiCenter}
                          className="px-4 py-2 rounded-xl bg-[#F0632E] text-white text-xs font-black"
                        >
                          🌊 Show All Chennai Businesses
                        </button>
                        <button
                          onClick={() => setMaxDistanceKm(60)}
                          className="px-4 py-2 rounded-xl bg-[#12122B] text-white text-xs font-bold"
                        >
                          Expand Radius (50+ km)
                        </button>
                      </div>
                    )}
                  </div>
                ) : (
                  <>
                    <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
                      {filteredBiz.slice(0, visibleBizCount).map((biz) => {
                        const rating = Number(biz.data.rating ?? biz.data.ratingAvg ?? 0);
                        const reviewCount = Number(
                          biz.data.reviewCount ?? biz.data.ratingCount ?? 0
                        );
                        return (
                          <Link
                            key={biz.id}
                            href={`/business/${biz.id}`}
                            className="block group focus:outline-none"
                          >
                            <div className="app-card h-full flex flex-col justify-between hover:shadow-lg hover:border-[#F0632E]/40 transition-all">
                              <div className="flex gap-3 items-start">
                                <div className="navy-icon-tile text-2xl flex-shrink-0">
                                  {getBusinessEmoji(biz.data)}
                                </div>
                                <div className="flex-1 min-w-0">
                                  <div className="flex items-center justify-between gap-1">
                                    <span className="pill-badge !text-[9px]">
                                      {biz.data.category || 'Local'}
                                    </span>
                                    {rating > 0 && (
                                      <div className="flex items-center gap-1 text-[11px] font-black text-[#B48A14]">
                                        <span>★</span>
                                        <span>{rating.toFixed(1)}</span>
                                        {reviewCount > 0 && (
                                          <span className="text-[#6B7280] text-[10px]">
                                            ({reviewCount})
                                          </span>
                                        )}
                                      </div>
                                    )}
                                  </div>
                                  <h3 className="font-black text-[15px] text-[#111827] group-hover:text-[#F0632E] transition-colors mt-1 truncate">
                                    {biz.data.name}
                                  </h3>
                                  <p className="text-[12px] text-[#6B7280] mt-0.5 truncate">
                                    {biz.data.address || biz.data.locality || 'Chennai, Tamil Nadu'}
                                  </p>
                                </div>
                              </div>

                              <div className="mt-3 pt-2.5 border-t border-[#F3F4F6] flex items-center justify-between">
                                <span className="text-[11px] font-bold text-[#F0632E]">
                                  📍{' '}
                                  {biz.distanceKm < 1
                                    ? `${Math.round(biz.distanceKm * 1000)} m away`
                                    : `${biz.distanceKm.toFixed(2)} km away`}
                                </span>
                                <span className="text-[11px] font-bold text-[#12122B]">
                                  Storefront →
                                </span>
                              </div>
                            </div>
                          </Link>
                        );
                      })}
                    </div>

                    {visibleBizCount < filteredBiz.length && (
                      <div className="text-center pt-6 flex flex-wrap justify-center gap-3">
                        <button
                          onClick={() => setVisibleBizCount((prev) => prev + 48)}
                          className="px-6 py-3 rounded-2xl bg-white hover:bg-[#F9FAFB] text-[#12122B] border border-[#E5E7EB] font-black text-xs shadow-sm"
                        >
                          Load More ({(filteredBiz.length - visibleBizCount).toLocaleString()} remaining)
                        </button>
                        <button
                          onClick={() => setVisibleBizCount(filteredBiz.length)}
                          className="px-6 py-3 rounded-2xl bg-[#12122B] text-white font-black text-xs shadow-sm"
                        >
                          Show All {filteredBiz.length.toLocaleString()}
                        </button>
                      </div>
                    )}
                  </>
                )}
              </div>
            </section>
          </div>
        </div>
      </main>

      <Footer />
      <BottomNav />
    </div>
  );
}
