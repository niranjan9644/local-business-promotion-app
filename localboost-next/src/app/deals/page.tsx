// src/app/deals/page.tsx
'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { collection, query, onSnapshot, Timestamp } from 'firebase/firestore';
import { auth, db } from '@/lib/firebase';
import { CATEGORIES, matchesCategory, getBusinessEmoji } from '@/lib/categories';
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
  discount: number;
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

function CountdownBadge({ expiresAt }: { expiresAt: any }) {
  const [rem, setRem] = useState('');
  useEffect(() => {
    const calc = () => {
      const expMs = getExpiryMillis(expiresAt);
      if (expMs === Infinity) {
        setRem('Active Deal');
        return;
      }
      const diff = expMs - Date.now();
      if (diff <= 0) {
        setRem('Expired');
        return;
      }
      const h = Math.floor(diff / 3600000);
      const m = Math.floor((diff % 3600000) / 60000);
      setRem(h > 0 ? `${h}h ${m}m left` : `${m}m left`);
    };
    calc();
    const id = setInterval(calc, 30000);
    return () => clearInterval(id);
  }, [expiresAt]);
  return <span className="countdown-chip">⏰ {rem}</span>;
}

export default function DealsPage() {
  const [activeCategory, setActiveCategory] = useState('all');
  const [minDiscount, setMinDiscount] = useState(0);
  const [offers, setOffers] = useState<Offer[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const now = Date.now();
    const mapOffer = (id: string, raw: any): Offer => {
      const exp = raw.expiresAt || raw.endAt;
      const disc = Number(raw.discount ?? raw.value ?? 0);
      return {
        id,
        title: raw.title || 'Flash Deal',
        businessName: raw.businessName || raw.name || 'Local Business',
        businessId: raw.businessId || '',
        category: raw.category || raw.businessCategory || 'Food',
        discountText:
          raw.discountText ||
          (disc > 0 ? `${disc}% OFF` : raw.title || 'Special Offer'),
        discount: disc,
        promoCode: raw.promoCode,
        expiresAt: exp,
        imageEmoji: raw.imageEmoji || raw.businessIcon || getBusinessEmoji(raw),
      };
    };

    const loadFallback = () => {
      fetch('/api/offers')
        .then((r) => (r.ok ? r.json() : { offers: [] }))
        .then((data) => {
          const items = (data.offers || [])
            .map((o: any) => mapOffer(o.id, o))
            .filter((o: Offer) => getExpiryMillis(o.expiresAt) > now)
            .sort((a: Offer, b: Offer) => getExpiryMillis(a.expiresAt) - getExpiryMillis(b.expiresAt));
          setOffers(items);
          setLoading(false);
        })
        .catch(() => setLoading(false));
    };

    if (!auth.currentUser) {
      loadFallback();
      return;
    }

    const q = query(collection(db, 'offers'));
    setLoading(true);
    const unsub = onSnapshot(
      q,
      (snap) => {
        const items: Offer[] = snap.docs
          .map((d) => mapOffer(d.id, d.data()))
          .filter((o) => getExpiryMillis(o.expiresAt) > now)
          .sort((a, b) => getExpiryMillis(a.expiresAt) - getExpiryMillis(b.expiresAt));
        setOffers(items);
        setLoading(false);
      },
      () => loadFallback()
    );
    return () => unsub();
  }, []);

  const filtered = offers.filter((o) => {
    const matchesCat = matchesCategory(o.category, o.businessName, activeCategory);
    const matchesDisc = o.discount >= minDiscount;
    return matchesCat && matchesDisc;
  });

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav md:pb-0">
      <Navbar />

      <div className="navy-header py-8 px-4 sm:px-6 lg:px-8">
        <div className="max-w-7xl mx-auto flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
          <div>
            <div className="flex items-center gap-2 mb-1">
              <span className="text-2xl">🔥</span>
              <h1 className="text-2xl sm:text-3xl font-black text-white">Active Flash Deals</h1>
            </div>
            <p className="text-white/65 text-xs sm:text-sm">
              Claim exclusive promotions from local businesses directly from Firestore /offers
            </p>
          </div>
          <div className="flex items-center gap-2 px-3 py-1.5 rounded-full bg-white/10 border border-white/15 text-xs font-bold">
            <span className="w-2 h-2 rounded-full bg-[#10B981] animate-ping" />
            <span>{filtered.length} Active Offers</span>
          </div>
        </div>
      </div>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex-1 w-full">
        <div className="lg:hidden flex gap-2 overflow-x-auto pb-3 mb-4 -mx-4 px-4 no-scrollbar">
          {CATEGORIES.map((c) => (
            <button
              key={c.id}
              onClick={() => setActiveCategory(c.slug)}
              className={`cat-pill ${activeCategory === c.slug ? 'active' : ''}`}
            >
              {c.icon} {c.shortLabel}
            </button>
          ))}
        </div>

        <div className="flex flex-col lg:flex-row gap-8">
          <aside className="hidden lg:block w-64 flex-shrink-0 space-y-6">
            <div className="bg-white rounded-3xl p-6 border border-[#E5E7EB] shadow-sm sticky top-24 space-y-6">
              <h3 className="font-black text-xs text-[#111827] uppercase tracking-wider">
                Filter Offers
              </h3>

              <div>
                <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-wider mb-2">
                  Category
                </p>
                <div className="space-y-1">
                  {CATEGORIES.map((c) => (
                    <button
                      key={c.id}
                      onClick={() => setActiveCategory(c.slug)}
                      className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs font-bold transition-colors ${
                        activeCategory === c.slug
                          ? 'bg-[#F0632E] text-white'
                          : 'hover:bg-[#F9FAFB] text-[#374151]'
                      }`}
                    >
                      <span>
                        {c.icon} {c.label}
                      </span>
                    </button>
                  ))}
                </div>
              </div>

              <div className="pt-2 border-t border-[#F3F4F6]">
                <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-wider mb-2">
                  Minimum Discount
                </p>
                <div className="grid grid-cols-3 gap-1.5">
                  {[0, 20, 30].map((d) => (
                    <button
                      key={d}
                      onClick={() => setMinDiscount(d)}
                      className={`py-1.5 rounded-lg text-xs font-bold transition-colors ${
                        minDiscount === d
                          ? 'bg-[#12122B] text-white'
                          : 'bg-[#F3F4F6] text-[#4B5563] hover:bg-[#E5E7EB]'
                      }`}
                    >
                      {d === 0 ? 'All' : `${d}%+`}
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </aside>

          <div className="flex-1 min-w-0">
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
            ) : filtered.length === 0 ? (
              <div className="app-card text-center py-14 bg-white">
                <span className="text-4xl block mb-2">🏷️</span>
                <p className="text-sm font-bold text-[#111827]">No deals nearby right now</p>
                <p className="text-xs text-[#6B7280] mt-1 max-w-md mx-auto">
                  Local businesses in your area release exclusive promotions daily. Check back soon
                  or create a new campaign from the merchant console!
                </p>
              </div>
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
                {filtered.map((offer) => (
                  <Link
                    key={offer.id}
                    href={`/deals/${offer.id}`}
                    className="block group focus:outline-none"
                  >
                    <div className="app-card h-full flex flex-col justify-between hover:shadow-lg hover:border-[#F0632E]/30 transition-all">
                      <div>
                        <div className="flex items-start justify-between gap-2 mb-3">
                          <div className="navy-icon-tile text-2xl flex-shrink-0">
                            {offer.imageEmoji}
                          </div>
                          <div className="flex flex-col items-end gap-1">
                            <span className="pill-badge !text-[9px]">
                              {offer.category?.toUpperCase() || 'DEAL'}
                            </span>
                            {offer.expiresAt && <CountdownBadge expiresAt={offer.expiresAt} />}
                          </div>
                        </div>

                        <h3 className="font-black text-[16px] text-[#111827] group-hover:text-[#F0632E] transition-colors line-clamp-1">
                          {offer.businessName}
                        </h3>
                        <p className="text-[14px] font-black text-[#F0632E] mt-1 line-clamp-1">
                          {offer.discountText}
                        </p>
                        <p className="text-xs text-[#6B7280] mt-1 line-clamp-1">{offer.title}</p>
                      </div>

                      <div className="mt-4 pt-3 border-t border-[#F3F4F6] flex items-center justify-between">
                        <span className="text-xs font-bold text-[#6B7280]">
                          {offer.promoCode ? `CODE: ${offer.promoCode}` : 'Instant Voucher'}
                        </span>
                        <span className="text-xs font-black text-[#12122B]">
                          Claim Deal →
                        </span>
                      </div>
                    </div>
                  </Link>
                ))}
              </div>
            )}
          </div>
        </div>
      </main>

      <Footer />
      <BottomNav />
    </div>
  );
}
