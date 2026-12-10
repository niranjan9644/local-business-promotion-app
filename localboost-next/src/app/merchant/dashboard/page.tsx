'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import {
  collection,
  query,
  where,
  onSnapshot,
  getDocs,
  getDoc,
  setDoc,
  doc,
  serverTimestamp,
  GeoPoint,
} from 'firebase/firestore';
import { geohashForLocation } from 'geofire-common';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

function getMillis(ts: any): number {
  if (!ts) return 0;
  if (typeof ts.toMillis === 'function') return ts.toMillis();
  if (typeof ts.toDate === 'function') return ts.toDate().getTime();
  if (ts.seconds) return ts.seconds * 1000;
  return 0;
}

export default function MerchantDashboardPage() {
  const router = useRouter();
  const { user, profile, loading: authLoading } = useAuth();

  const [business, setBusiness] = useState<any | null>(null);
  const [bizChecked, setBizChecked] = useState(false);

  // One-time business creation form (when /businesses/{uid} does not exist yet)
  const [bizName, setBizName] = useState('');
  const [bizCategory, setBizCategory] = useState('Food');
  const [bizAddress, setBizAddress] = useState('');
  const [creatingBiz, setCreatingBiz] = useState(false);
  const [createError, setCreateError] = useState('');

  const [totalViews, setTotalViews] = useState<number | null>(null);
  const [claimsToday, setClaimsToday] = useState<number | null>(null);
  const [totalClaims, setTotalClaims] = useState<number | null>(null);
  const [inventoryCount, setInventoryCount] = useState<number | null>(null);
  const [activeOffers, setActiveOffers] = useState<any[]>([]);
  const [recentRedemptions, setRecentRedemptions] = useState<any[]>([]);

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }

    // Load merchant's single business doc at /businesses/{uid}
    getDoc(doc(db, 'businesses', user.uid))
      .then((snap) => {
        if (snap.exists()) {
          setBusiness({ id: snap.id, ...snap.data() });
        }
        setBizChecked(true);
      })
      .catch(() => setBizChecked(true));

    // Active offers where businessId == user.uid
    const nowMs = Date.now();
    const offersUnsub = onSnapshot(
      query(collection(db, 'offers'), where('businessId', '==', user.uid)),
      (snap) => {
        const active = snap.docs
          .map((d) => ({ id: d.id, ...d.data() } as any))
          .filter((o) => {
            const expMs = getMillis(o.expiresAt || o.endAt);
            return expMs === 0 || expMs > nowMs;
          });
        setActiveOffers(active);
      }
    );

    // Redemptions where businessId == user.uid
    getDocs(query(collection(db, 'redemptions'), where('businessId', '==', user.uid)))
      .then((snap) => {
        const docs = snap.docs
          .map((d) => ({ id: d.id, ...d.data() } as any))
          .sort(
            (a, b) =>
              getMillis(b.claimedAt || b.redeemedAt) - getMillis(a.claimedAt || a.redeemedAt)
          );
        setRecentRedemptions(docs.slice(0, 5));
        setTotalClaims(docs.length);

        const todayStart = new Date();
        todayStart.setHours(0, 0, 0, 0);
        const todayCount = docs.filter(
          (d) => getMillis(d.claimedAt || d.redeemedAt) >= todayStart.getTime()
        ).length;
        setClaimsToday(todayCount);
      })
      .catch(() => {
        setTotalClaims(0);
        setClaimsToday(0);
      });

    // Analytics events where businessId == user.uid
    getDocs(query(collection(db, 'analytics_events'), where('businessId', '==', user.uid)))
      .then((snap) => setTotalViews(snap.size))
      .catch(() => setTotalViews(0));

    // Inventory count at /businesses/{uid}/inventory
    getDocs(collection(db, 'businesses', user.uid, 'inventory'))
      .then((snap) => setInventoryCount(snap.size))
      .catch(() => setInventoryCount(0));

    return () => offersUnsub();
  }, [user, authLoading, router]);

  const handleCreateBusiness = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user || !bizName.trim()) return;
    setCreatingBiz(true);
    setCreateError('');

    try {
      let lat = 13.0827;
      let lng = 80.2707;
      const savedLoc = localStorage.getItem('lb_location');
      if (savedLoc) {
        try {
          const parsed = JSON.parse(savedLoc);
          if (typeof parsed.lat === 'number' && typeof parsed.lng === 'number') {
            lat = parsed.lat;
            lng = parsed.lng;
          }
        } catch (_) {}
      }

      const geohash = geohashForLocation([lat, lng]);
      const payload = {
        ownerUid: user.uid,
        name: bizName.trim(),
        category: bizCategory,
        address: bizAddress.trim(),
        email: user.email || '',
        phone: profile?.phone || '',
        lat,
        lng,
        geoPoint: new GeoPoint(lat, lng),
        geohash,
        status: 'active',
        claimed: true,
        source: 'merchant',
        subscriptionPlan: 'Free',
        ratingAvg: 0,
        ratingCount: 0,
        createdAt: serverTimestamp(),
      };

      // Created only once at merchant's own UID per firestore.rules
      await setDoc(doc(db, 'businesses', user.uid), payload);
      setBusiness({ id: user.uid, ...payload });
    } catch (err: any) {
      setCreateError(err?.message || 'Failed to create business listing.');
    } finally {
      setCreatingBiz(false);
    }
  };

  const planBadge = business?.subscriptionPlan || 'Free';

  return (
    <div className="min-h-screen bg-[#FBF7F0] page-with-bottom-nav">
      <Navbar />

      <div className="navy-header px-5 py-6">
        <div className="max-w-4xl mx-auto">
          <div className="flex items-center justify-between mb-1">
            <h1 className="text-white font-black text-[20px]">Merchant Dashboard</h1>
            <Link
              href="/merchant/subscriptions"
              className="flex items-center gap-1 px-3 py-1 bg-[#D4AF37] rounded-full text-[10px] font-black text-[#12122B]"
            >
              ⚡ {planBadge.toUpperCase()} PLAN
            </Link>
          </div>
          <p className="text-white/65 text-[12px]">
            {business?.name
              ? `${business.name} · ${business.category || 'Local Business'}`
              : 'Manage active deals, campaigns, inventory, and analytics'}
          </p>
        </div>
      </div>

      <div className="max-w-4xl mx-auto px-4 py-5 space-y-5">
        {business && (!business.geoPoint && !business.lat) && (
          <div className="app-card border-2 border-[#F0632E]/40 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3">
            <div>
              <p className="font-black text-sm text-[#111827]">
                📍 Complete your Storefront Location
              </p>
              <p className="text-xs text-[#6B7280] mt-0.5">
                Your business account ({business.name}) doesn&apos;t have GPS coordinates or a
                street address set yet.
              </p>
            </div>
            <Link
              href="/merchant/settings"
              className="px-4 py-2 rounded-xl bg-[#F0632E] text-white text-xs font-black whitespace-nowrap"
            >
              Set Store Location →
            </Link>
          </div>
        )}

        {/* One-time business setup if /businesses/{uid} doesn't exist */}
        {bizChecked && !business && (
          <form
            onSubmit={handleCreateBusiness}
            className="app-card space-y-4 border-2 border-[#F0632E]/40"
          >
            <div>
              <h2 className="font-black text-base text-[#111827]">
                Set Up Your Business Storefront
              </h2>
              <p className="text-xs text-[#6B7280] mt-0.5">
                Creates your business listing once at /businesses/{user?.uid}
              </p>
            </div>
            {createError && <div className="flash-error text-xs">{createError}</div>}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <input
                type="text"
                value={bizName}
                onChange={(e) => setBizName(e.target.value)}
                placeholder="Business Name (e.g. Brew & Bloom Coffee)"
                required
                className="px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
              />
              <select
                value={bizCategory}
                onChange={(e) => setBizCategory(e.target.value)}
                className="px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E] bg-white"
              >
                <option value="Food">Food</option>
                <option value="Cafe">Cafe</option>
                <option value="Shops">Shops</option>
                <option value="Health">Health</option>
                <option value="Services">Services</option>
              </select>
            </div>
            <input
              type="text"
              value={bizAddress}
              onChange={(e) => setBizAddress(e.target.value)}
              placeholder="Storefront street address"
              required
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
            />
            <button type="submit" disabled={creatingBiz} className="btn-primary">
              {creatingBiz ? 'Creating Storefront…' : 'Create Business Storefront →'}
            </button>
          </form>
        )}

        {/* Primary Actions */}
        <div className="grid grid-cols-3 gap-3">
          <Link href="/merchant/deals/new" className="btn-primary !py-3 text-[12px] sm:text-[13px]">
            + Create Flash Deal
          </Link>
          <Link
            href="/merchant/scanner"
            className="py-3 bg-white border border-[#E5E7EB] rounded-xl text-center font-bold text-[12px] sm:text-[13px] text-[#111827] hover:border-[#F0632E]"
          >
            📷 QR Scanner
          </Link>
          <Link
            href="/merchant/analytics"
            className="py-3 bg-white border border-[#E5E7EB] rounded-xl text-center font-bold text-[12px] sm:text-[13px] text-[#111827] hover:border-[#F0632E]"
          >
            📊 Analytics
          </Link>
        </div>

        {/* Real Firestore Stats Grid */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
          {[
            { label: 'Total Views', icon: '👁️', value: totalViews ?? '—' },
            { label: 'Claims Today', icon: '🎯', value: claimsToday ?? '—' },
            { label: 'Active Deals', icon: '🔥', value: activeOffers.length },
            { label: 'Total Redemptions', icon: '🧾', value: totalClaims ?? '—' },
          ].map((stat) => (
            <div key={stat.label} className="app-card">
              <span className="text-2xl">{stat.icon}</span>
              <p className="font-black text-[22px] text-[#111827] mt-1">{stat.value}</p>
              <p className="text-[11px] text-[#6B7280] font-bold">{stat.label}</p>
            </div>
          ))}
        </div>

        {/* Active Deals */}
        <div>
          <div className="flex justify-between items-center mb-3">
            <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest">
              Active Deals ({activeOffers.length})
            </p>
            <Link href="/merchant/deals/new" className="text-[12px] font-bold text-[#F0632E]">
              + New Deal
            </Link>
          </div>
          {activeOffers.length === 0 ? (
            <div className="app-card text-center py-6">
              <p className="text-[#6B7280] text-sm">
                No active deals yet. Create one to attract nearby customers!
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {activeOffers.map((o) => (
                <Link key={o.id} href={`/deals/${o.id}`} className="app-card flex gap-3 items-center hover:border-[#F0632E]">
                  <span className="text-2xl">{o.imageEmoji || '🏷️'}</span>
                  <div className="flex-1 min-w-0">
                    <p className="font-black text-[14px] text-[#111827] truncate">
                      {o.discountText || `${o.discount || 0}% OFF`}
                    </p>
                    <p className="text-[11px] text-[#6B7280] truncate">{o.title}</p>
                  </div>
                  {o.discount ? (
                    <span className="text-[16px] font-black text-[#F0632E]">-{o.discount}%</span>
                  ) : null}
                </Link>
              ))}
            </div>
          )}
        </div>

        {/* Recent Redemptions */}
        <div>
          <div className="flex justify-between items-center mb-3">
            <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest">
              Recent Redemptions
            </p>
            <Link href="/merchant/payouts" className="text-[12px] font-bold text-[#F0632E]">
              View Payouts →
            </Link>
          </div>
          {recentRedemptions.length === 0 ? (
            <div className="app-card text-center py-6">
              <p className="text-[#6B7280] text-sm">No redemptions recorded yet.</p>
            </div>
          ) : (
            <div className="space-y-2.5">
              {recentRedemptions.map((r: any) => {
                const ts = r.claimedAt || r.redeemedAt;
                return (
                  <div key={r.id} className="app-card flex gap-3 items-center">
                    <div className="w-9 h-9 rounded-full bg-[rgba(16,185,129,0.1)] flex items-center justify-center text-lg">
                      ✅
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="font-black text-[13px] truncate">
                        {r.userName || r.userId} · {r.discount ? `${r.discount}% OFF` : 'Voucher'}
                      </p>
                      {ts?.toDate && (
                        <p className="text-[11px] text-[#6B7280]">
                          {ts.toDate().toLocaleString()}
                        </p>
                      )}
                    </div>
                    <span className="pill-badge !text-[9px]">{r.status || 'claimed'}</span>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Merchant Tools Nav */}
        <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
          {[
            { icon: '📦', label: `Inventory (${inventoryCount ?? '—'})`, href: '/merchant/inventory' },
            { icon: '💰', label: 'Revenue & Payouts', href: '/merchant/payouts' },
            { icon: '💎', label: 'Subscription Plans', href: '/merchant/subscriptions' },
            { icon: '👥', label: 'Customers', href: '/merchant/customers' },
            { icon: '⚙️', label: 'Storefront Settings', href: '/merchant/settings' },
            ...(business
              ? [{ icon: '🏪', label: 'Public Storefront', href: `/business/${business.id}` }]
              : []),
          ].map((item) => (
            <Link key={item.href} href={item.href} className="app-card flex items-center gap-3 hover:border-[#F0632E]">
              <div className="w-9 h-9 rounded-xl bg-[#FBF7F0] flex items-center justify-center text-base">
                {item.icon}
              </div>
              <span className="font-bold text-[12.5px] text-[#111827] flex-1 truncate">
                {item.label}
              </span>
              <span className="text-[#D1D5DB]">›</span>
            </Link>
          ))}
        </div>
      </div>

      <BottomNav />
    </div>
  );
}
