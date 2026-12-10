'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { collection, query, where, getDocs } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

interface DayStats {
  key: string;
  label: string;
  views: number;
  claims: number;
}

function getDateFromDoc(ts: any): Date | null {
  if (!ts) return null;
  if (typeof ts.toDate === 'function') return ts.toDate();
  if (ts.seconds) return new Date(ts.seconds * 1000);
  return null;
}

export default function AnalyticsPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();
  const [stats, setStats] = useState<DayStats[]>([]);
  const [eventBreakdown, setEventBreakdown] = useState<Record<string, number>>({});
  const [totals, setTotals] = useState({ views: 0, claims: 0, conversionPct: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }

    const load = async () => {
      const days: DayStats[] = [];
      const now = new Date();
      for (let i = 6; i >= 0; i--) {
        const d = new Date(now);
        d.setDate(d.getDate() - i);
        const key = d.toISOString().slice(0, 10);
        days.push({
          key,
          label: d.toLocaleDateString('en', { weekday: 'short' }),
          views: 0,
          claims: 0,
        });
      }

      try {
        const [eventsSnap, redemptionsSnap] = await Promise.all([
          getDocs(query(collection(db, 'analytics_events'), where('businessId', '==', user.uid))),
          getDocs(query(collection(db, 'redemptions'), where('businessId', '==', user.uid))),
        ]);

        const breakdown: Record<string, number> = {};
        eventsSnap.docs.forEach((docSnap) => {
          const d = docSnap.data();
          const typeKey = String(d.type || 'view');
          breakdown[typeKey] = (breakdown[typeKey] || 0) + 1;

          const dt = getDateFromDoc(d.createdAt || d.timestamp);
          if (dt) {
            const key = dt.toISOString().slice(0, 10);
            const entry = days.find((day) => day.key === key);
            if (entry) entry.views++;
          }
        });

        redemptionsSnap.docs.forEach((docSnap) => {
          const d = docSnap.data();
          const dt = getDateFromDoc(d.claimedAt || d.redeemedAt);
          if (dt) {
            const key = dt.toISOString().slice(0, 10);
            const entry = days.find((day) => day.key === key);
            if (entry) entry.claims++;
          }
        });

        setStats(days);
        setEventBreakdown(breakdown);
        const totalViews = eventsSnap.size;
        const totalClaims = redemptionsSnap.size;
        const conversionPct =
          totalViews > 0 ? Math.round((totalClaims / totalViews) * 1000) / 10 : 0;
        setTotals({ views: totalViews, claims: totalClaims, conversionPct });
      } catch (err) {
        console.error('Analytics load error:', err);
      } finally {
        setLoading(false);
      }
    };

    load();
  }, [user, authLoading, router]);

  const maxViews = Math.max(...stats.map((s) => s.views), 1);
  const maxClaims = Math.max(...stats.map((s) => s.claims), 1);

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
            <h1 className="text-white font-black text-[18px]">Analytics &amp; Campaign Insights</h1>
            <p className="text-white/60 text-[11px]">
              Computed strictly from /analytics_events and /redemptions for your business
            </p>
          </div>
        </div>
      </div>

      <div className="max-w-3xl mx-auto px-4 py-5 space-y-4">
        <div className="grid grid-cols-3 gap-3">
          {[
            { icon: '👁️', label: 'Total Events', value: totals.views },
            { icon: '🎯', label: 'Total Claims', value: totals.claims },
            { icon: '📈', label: 'Claim Rate', value: `${totals.conversionPct}%` },
          ].map((s) => (
            <div key={s.label} className="app-card text-center">
              <span className="text-2xl">{s.icon}</span>
              <p className="font-black text-[20px] text-[#111827] mt-1">
                {loading ? '—' : s.value}
              </p>
              <p className="text-[10px] text-[#6B7280] font-bold uppercase tracking-wide mt-0.5">
                {s.label}
              </p>
            </div>
          ))}
        </div>

        {/* Views Chart */}
        <div className="app-card">
          <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest mb-4">
            Analytics Events — Last 7 Days
          </p>
          {loading ? (
            <div className="flex items-end gap-2 h-28">
              {[40, 60, 35, 80, 50, 70, 45].map((h, i) => (
                <div key={i} className="flex-1 skeleton rounded-t-lg" style={{ height: `${h}px` }} />
              ))}
            </div>
          ) : (
            <div className="flex items-end gap-2 h-32">
              {stats.map((day) => (
                <div key={day.key} className="flex-1 flex flex-col items-center gap-1">
                  <div
                    className="w-full rounded-t-lg transition-all"
                    style={{
                      height: `${Math.max(4, (day.views / maxViews) * 96)}px`,
                      background: 'linear-gradient(180deg, #F0632E 0%, #D8521F 100%)',
                    }}
                  />
                  <span className="text-[9px] font-bold text-[#6B7280]">{day.label}</span>
                  <span className="text-[10px] font-black text-[#111827]">{day.views}</span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Claims Chart */}
        <div className="app-card">
          <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest mb-4">
            Deal Redemptions — Last 7 Days
          </p>
          {loading ? (
            <div className="flex items-end gap-2 h-28">
              {Array.from({ length: 7 }).map((_, i) => (
                <div key={i} className="skeleton flex-1 rounded-t-lg h-16" />
              ))}
            </div>
          ) : (
            <div className="flex items-end gap-2 h-32">
              {stats.map((day) => (
                <div key={day.key} className="flex-1 flex flex-col items-center gap-1">
                  <div
                    className="w-full rounded-t-lg transition-all"
                    style={{
                      height: `${Math.max(4, (day.claims / maxClaims) * 96)}px`,
                      background: 'linear-gradient(180deg, #D4AF37 0%, #B8962C 100%)',
                    }}
                  />
                  <span className="text-[9px] font-bold text-[#6B7280]">{day.label}</span>
                  <span className="text-[10px] font-black text-[#111827]">{day.claims}</span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Event Type Breakdown */}
        <div className="app-card">
          <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest mb-3">
            Event Breakdown
          </p>
          {Object.keys(eventBreakdown).length === 0 ? (
            <p className="text-xs text-[#6B7280]">No analytics events recorded yet.</p>
          ) : (
            <div className="space-y-2">
              {Object.entries(eventBreakdown).map(([type, count]) => (
                <div key={type} className="flex items-center justify-between text-xs py-1.5 border-b border-[#F3F4F6] last:border-0">
                  <span className="font-bold text-[#111827]">{type}</span>
                  <span className="pill-badge">{count}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <BottomNav />
    </div>
  );
}
