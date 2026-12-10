'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { collection, query, where, getDocs } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

interface Redemption {
  id: string;
  claimedAt?: any;
  redeemedAt?: any;
  discount?: number;
  amount?: number;
  billAmount?: number;
  userId: string;
  userName?: string;
  status?: string;
}

function getDate(ts: any): Date | null {
  if (!ts) return null;
  if (typeof ts.toDate === 'function') return ts.toDate();
  if (ts.seconds) return new Date(ts.seconds * 1000);
  return null;
}

export default function PayoutsPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();
  const [redemptions, setRedemptions] = useState<Redemption[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }
    getDocs(query(collection(db, 'redemptions'), where('businessId', '==', user.uid)))
      .then((snap) => {
        const list = snap.docs
          .map((d) => ({ id: d.id, ...d.data() } as Redemption))
          .sort((a, b) => {
            const da = getDate(a.claimedAt || a.redeemedAt)?.getTime() ?? 0;
            const dbTime = getDate(b.claimedAt || b.redeemedAt)?.getTime() ?? 0;
            return dbTime - da;
          });
        setRedemptions(list);
      })
      .finally(() => setLoading(false));
  }, [user, authLoading, router]);

  const now = new Date();
  const thisMonth = redemptions.filter((r) => {
    const d = getDate(r.claimedAt || r.redeemedAt);
    return d && d.getMonth() === now.getMonth() && d.getFullYear() === now.getFullYear();
  });

  const recordedRevenue = redemptions.reduce(
    (sum, r) => sum + Number(r.amount ?? r.billAmount ?? 0),
    0
  );
  const avgDiscount =
    redemptions.length > 0
      ? Math.round(
          redemptions.reduce((sum, r) => sum + Number(r.discount ?? 0), 0) / redemptions.length
        )
      : 0;

  return (
    <div className="min-h-screen bg-[#FBF7F0] page-with-bottom-nav">
      <Navbar />
      <div className="navy-header px-5 py-6">
        <div className="max-w-3xl mx-auto flex items-center gap-3">
          <button
            onClick={() => router.back()}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <div>
            <h1 className="text-white font-black text-[18px]">Revenue &amp; Payouts</h1>
            <p className="text-white/60 text-[11px]">
              Computed directly from /redemptions for your business
            </p>
          </div>
        </div>
      </div>

      <div className="max-w-3xl mx-auto px-4 py-5 space-y-4">
        <div className="grid grid-cols-3 gap-3">
          {[
            { icon: '🎯', label: 'Total Redemptions', value: redemptions.length },
            { icon: '📅', label: 'This Month', value: thisMonth.length },
            {
              icon: '💰',
              label: recordedRevenue > 0 ? 'Recorded Volume' : 'Avg Discount',
              value: recordedRevenue > 0 ? `₹${recordedRevenue}` : `${avgDiscount}%`,
            },
          ].map((s) => (
            <div key={s.label} className="app-card text-center">
              <span className="text-2xl">{s.icon}</span>
              <p className="font-black text-[18px] text-[#111827] mt-1">
                {loading ? '—' : s.value}
              </p>
              <p className="text-[10px] text-[#6B7280] font-bold uppercase tracking-wide mt-0.5">
                {s.label}
              </p>
            </div>
          ))}
        </div>

        <div>
          <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest mb-3">
            Redemption Ledger
          </p>
          {loading ? (
            <div className="app-card">
              <div className="skeleton h-12 w-full" />
            </div>
          ) : redemptions.length === 0 ? (
            <div className="app-card text-center py-8">
              <p className="text-[#6B7280] text-sm">No redemptions recorded yet.</p>
            </div>
          ) : (
            <div className="space-y-3">
              {redemptions.map((r) => {
                const dt = getDate(r.claimedAt || r.redeemedAt);
                const val = Number(r.amount ?? r.billAmount ?? 0);
                return (
                  <div key={r.id} className="app-card flex gap-3 items-center">
                    <div className="w-10 h-10 rounded-xl bg-[rgba(16,185,129,0.1)] flex items-center justify-center text-lg">
                      ✅
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="font-black text-[13px] truncate">
                        {r.userName || r.userId} ·{' '}
                        {r.discount ? `${r.discount}% OFF` : 'Redeemed Voucher'}
                      </p>
                      {dt && (
                        <p className="text-[11px] text-[#6B7280]">{dt.toLocaleString()}</p>
                      )}
                    </div>
                    <span className="font-black text-[13px] text-[#10B981]">
                      {val > 0 ? `₹${val}` : r.status || 'claimed'}
                    </span>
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
