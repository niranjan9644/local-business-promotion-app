'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { collection, query, where, getDocs } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

const TIER_CONFIG = [
  { min: 0, max: 499, name: 'Bronze', icon: '🥉', color: '#9A5B13', next: 500 },
  { min: 500, max: 1499, name: 'Silver', icon: '🥈', color: '#4B5563', next: 1500 },
  { min: 1500, max: 4999, name: 'Gold', icon: '🥇', color: '#B48A14', next: 5000 },
  { min: 5000, max: Infinity, name: 'Platinum', icon: '💎', color: '#0369A1', next: null },
];

interface Redemption {
  id: string;
  businessName?: string;
  claimedAt?: any;
  redeemedAt?: any;
  discount?: number;
  status?: string;
}

export default function LoyaltyPage() {
  const router = useRouter();
  const { user, profile, loading: authLoading } = useAuth();
  const [history, setHistory] = useState<Redemption[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }
    getDocs(query(collection(db, 'redemptions'), where('userId', '==', user.uid)))
      .then((snap) => {
        const list = snap.docs
          .map((d) => ({ id: d.id, ...d.data() } as Redemption))
          .sort(
            (a, b) =>
              ((b.claimedAt || b.redeemedAt)?.toMillis?.() ?? 0) -
              ((a.claimedAt || a.redeemedAt)?.toMillis?.() ?? 0)
          );
        setHistory(list);
      })
      .catch((err) => console.error('[Loyalty] load error:', err))
      .finally(() => setLoading(false));
  }, [user, authLoading, router]);

  const pts = profile?.loyaltyPoints ?? history.length * 10;
  const tier = TIER_CONFIG.find((t) => pts >= t.min && pts <= t.max) ?? TIER_CONFIG[0];
  const nextTierIdx = TIER_CONFIG.findIndex((t) => t.name === tier.name) + 1;
  const nextTier = nextTierIdx < TIER_CONFIG.length ? TIER_CONFIG[nextTierIdx] : null;
  const progressPct = nextTier
    ? Math.min(100, ((pts - tier.min) / (nextTier.min - tier.min)) * 100)
    : 100;

  // 10-stamp card progress from real redemptions
  const stampsInCard = history.length % 10;

  return (
    <div className="min-h-screen bg-[#FBF7F0] page-with-bottom-nav">
      <Navbar />
      <div className="navy-header px-5 pt-6 pb-8">
        <div className="max-w-2xl mx-auto">
          <div className="flex items-center gap-3 mb-5">
            <button
              onClick={() => router.back()}
              className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
            >
              ←
            </button>
            <h1 className="text-white font-black text-[18px]">Loyalty Stamp Wallet</h1>
          </div>

          <div className="bg-white/15 rounded-2xl p-5 border border-white/20">
            <p className="text-white/80 text-[11px] font-black uppercase tracking-widest">
              Your Loyalty Balance
            </p>
            <p className="text-[42px] font-black text-white mt-1 leading-none">
              {pts}
              <span className="text-sm font-bold text-white/80 ml-1">pts</span>
              <span className="text-[24px] ml-2">{tier.icon}</span>
            </p>
            <p className="font-black text-[14px] text-[#FCD34D] mt-1">
              {tier.name} Member
            </p>

            <div className="mt-4">
              <div className="flex justify-between text-[11px] text-white/60 mb-1">
                <span>{pts} pts</span>
                {nextTier && (
                  <span>
                    {nextTier.icon} {nextTier.name} at {nextTier.min} pts
                  </span>
                )}
              </div>
              <div className="h-3 bg-white/20 rounded-full overflow-hidden">
                <div
                  className="h-full rounded-full transition-all"
                  style={{ width: `${progressPct}%`, background: tier.color }}
                />
              </div>
              {nextTier && (
                <p className="text-white/60 text-[10px] mt-1">
                  {Math.max(0, nextTier.min - pts)} more points to {nextTier.name}
                </p>
              )}
            </div>
          </div>
        </div>
      </div>

      <div className="max-w-2xl mx-auto px-4 py-5 space-y-5">
        {/* Stamp Card (10 stamps) */}
        <div className="app-card">
          <div className="flex items-center justify-between mb-3">
            <p className="text-xs font-black text-[#111827] uppercase tracking-wider">
              Digital Stamp Card ({stampsInCard}/10 Stamps)
            </p>
            <span className="pill-badge">{history.length} Total Redemptions</span>
          </div>
          <div className="grid grid-cols-5 gap-2">
            {Array.from({ length: 10 }).map((_, idx) => {
              const filled = idx < stampsInCard;
              return (
                <div
                  key={idx}
                  className={`h-12 rounded-xl flex items-center justify-center font-black text-sm border ${
                    filled
                      ? 'bg-[#F0632E] text-white border-[#F0632E]'
                      : 'bg-[#FBF7F0] text-[#9CA3AF] border-dashed border-[#D1D5DB]'
                  }`}
                >
                  {filled ? '⚡' : idx + 1}
                </div>
              );
            })}
          </div>
        </div>

        {/* Tier grid */}
        <div className="grid grid-cols-4 gap-2">
          {TIER_CONFIG.map((t) => (
            <div
              key={t.name}
              className={`app-card !p-3 text-center ${
                t.name === tier.name ? 'border-2' : 'opacity-60'
              }`}
              style={t.name === tier.name ? { borderColor: t.color } : {}}
            >
              <p className="text-xl mb-0.5">{t.icon}</p>
              <p className="text-[10px] font-black" style={{ color: t.color }}>
                {t.name}
              </p>
              <p className="text-[9px] text-[#6B7280]">{t.min}+ pts</p>
            </div>
          ))}
        </div>

        {/* Claim History */}
        <div>
          <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest mb-3">
            Redemption History
          </p>
          {loading ? (
            <div className="app-card">
              <div className="skeleton h-12 w-full" />
            </div>
          ) : history.length === 0 ? (
            <div className="app-card text-center py-8">
              <p className="text-[#6B7280] text-sm">No vouchers redeemed yet.</p>
              <Link href="/deals" className="text-xs font-bold text-[#F0632E] mt-2 inline-block">
                Claim your first flash deal →
              </Link>
            </div>
          ) : (
            <div className="space-y-3">
              {history.map((r) => {
                const ts = r.claimedAt || r.redeemedAt;
                return (
                  <div key={r.id} className="app-card flex gap-3 items-center">
                    <div className="w-10 h-10 rounded-xl bg-[rgba(240,99,46,0.1)] flex items-center justify-center text-xl">
                      🎁
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="font-black text-[13px] text-[#111827] truncate">
                        {r.businessName || 'Local Business'}
                      </p>
                      <p className="text-[11px] text-[#6B7280]">
                        {r.discount ? `${r.discount}% OFF` : 'Voucher'} · {r.status || 'claimed'}
                      </p>
                      {ts?.toDate && (
                        <p className="text-[10px] text-[#9CA3AF]">
                          {ts.toDate().toLocaleDateString()}
                        </p>
                      )}
                    </div>
                    <span className="text-[11px] font-black text-[#10B981]">+10 pts</span>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </div>
      <BottomNav />
    </div>
  );
}
