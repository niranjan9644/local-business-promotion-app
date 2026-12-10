'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import {
  collection,
  query,
  onSnapshot,
  doc,
  updateDoc,
  limit,
} from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

interface NotificationItem {
  id: string;
  title: string;
  body: string;
  type: string;
  read: boolean;
  createdAt: any;
  href?: string;
}

export default function NotificationsPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();
  const [userNotifs, setUserNotifs] = useState<NotificationItem[]>([]);
  const [dealAlerts, setDealAlerts] = useState<NotificationItem[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }

    const unsubUser = onSnapshot(
      collection(db, 'users', user.uid, 'notifications'),
      (snap) => {
        const items = snap.docs
          .map((d) => ({ id: d.id, ...d.data() } as NotificationItem))
          .sort((a, b) => (b.createdAt?.toMillis?.() ?? 0) - (a.createdAt?.toMillis?.() ?? 0));
        setUserNotifs(items);
        setLoading(false);
      },
      () => setLoading(false)
    );

    const unsubOffers = onSnapshot(
      query(collection(db, 'offers'), limit(10)),
      (snap) => {
        const alerts: NotificationItem[] = snap.docs.map((d) => {
          const o = d.data() as any;
          return {
            id: `offer_${d.id}`,
            title: `Flash Deal Alert: ${o.businessName || 'Local Business'}`,
            body: o.discountText || o.title || 'New offer available now',
            type: 'deal',
            read: false,
            createdAt: o.createdAt,
            href: `/deals/${d.id}`,
          };
        });
        setDealAlerts(alerts);
      },
      () => {}
    );

    return () => {
      unsubUser();
      unsubOffers();
    };
  }, [user, authLoading, router]);

  const markRead = async (notif: NotificationItem) => {
    if (notif.href) {
      router.push(notif.href);
      return;
    }
    if (!user || notif.id.startsWith('offer_')) return;
    await updateDoc(doc(db, 'users', user.uid, 'notifications', notif.id), { read: true });
  };

  const iconFor = (type: string) => {
    if (type === 'deal') return '⚡';
    if (type === 'redemption') return '✅';
    if (type === 'loyalty') return '⭐';
    if (type === 'review') return '💬';
    return '🔔';
  };

  const combined = [...userNotifs, ...dealAlerts];

  return (
    <div className="min-h-screen bg-[#FBF7F0] page-with-bottom-nav">
      <Navbar />
      <div className="navy-header px-5 py-6">
        <div className="max-w-2xl mx-auto flex items-center gap-3">
          <button
            onClick={() => router.back()}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <div>
            <h1 className="text-white font-black text-[18px]">Notifications Hub</h1>
            <p className="text-white/60 text-[11px]">
              Flash deal alerts, voucher redemptions &amp; activity
            </p>
          </div>
        </div>
      </div>

      <div className="max-w-2xl mx-auto px-4 py-5 space-y-3">
        {loading ? (
          Array.from({ length: 4 }).map((_, i) => (
            <div key={i} className="app-card flex gap-3">
              <div className="skeleton w-10 h-10 rounded-xl" />
              <div className="flex-1 space-y-2">
                <div className="skeleton h-3 w-24 rounded" />
                <div className="skeleton h-4 w-40 rounded" />
              </div>
            </div>
          ))
        ) : combined.length === 0 ? (
          <div className="app-card text-center py-10">
            <div className="text-4xl mb-3">🔔</div>
            <p className="font-bold text-[#111827]">No notifications yet</p>
            <p className="text-[12px] text-[#6B7280] mt-1">
              Claim flash deals or leave reviews to see activity here.
            </p>
            <Link href="/deals" className="text-xs font-bold text-[#F0632E] mt-3 inline-block">
              Browse Flash Deals →
            </Link>
          </div>
        ) : (
          combined.map((n) => (
            <button
              key={n.id}
              onClick={() => markRead(n)}
              className={`w-full text-left app-card flex gap-3 items-start transition-colors ${
                !n.read ? 'border-[#F0632E]/50 bg-[rgba(240,99,46,0.03)]' : ''
              }`}
            >
              <div className="w-10 h-10 rounded-xl bg-[#FBF7F0] flex items-center justify-center text-xl flex-shrink-0">
                {iconFor(n.type)}
              </div>
              <div className="flex-1 min-w-0">
                <p className="font-black text-[14px] text-[#111827]">{n.title}</p>
                <p className="text-[12px] text-[#6B7280] mt-0.5">{n.body}</p>
              </div>
              {!n.read && <div className="w-2 h-2 bg-[#F0632E] rounded-full mt-1.5 flex-shrink-0" />}
            </button>
          ))
        )}
      </div>
      <BottomNav />
    </div>
  );
}
