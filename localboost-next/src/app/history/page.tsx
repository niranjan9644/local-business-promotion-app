'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { collection, query, where, getDocs } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';

interface DealHistoryItem {
  id: string;
  businessName?: string;
  discount?: number;
  claimedAt?: any;
  status?: string;
  offerId?: string;
}

export default function DealHistoryPage() {
  const router = useRouter();
  const { user } = useAuth();
  const [history, setHistory] = useState<DealHistoryItem[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!user) {
      router.push('/auth/login');
      return;
    }

    const loadHistory = async () => {
      try {
        const snap = await getDocs(
          query(collection(db, 'redemptions'), where('userId', '==', user.uid))
        );
        const list = snap.docs.map((d) => ({ id: d.id, ...d.data() } as DealHistoryItem));
        setHistory(list);
      } catch (err) {
        console.error('Error fetching deal history:', err);
      } finally {
        setLoading(false);
      }
    };

    loadHistory();
  }, [user, router]);

  return (
    <div className="min-h-screen bg-[#FBF7F0] pb-8">
      <div className="navy-header px-5 pt-12 pb-5">
        <div className="flex items-center gap-3">
          <button
            onClick={() => router.back()}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <div>
            <h1 className="text-white font-black text-[18px]">Deal History</h1>
            <p className="text-white/60 text-[11px]">All flash deals and vouchers you have claimed</p>
          </div>
        </div>
      </div>

      <div className="px-4 py-4 space-y-3">
        {loading ? (
          Array.from({ length: 3 }).map((_, i) => (
            <div key={i} className="app-card flex gap-3">
              <div className="skeleton w-12 h-12 rounded-2xl" />
              <div className="flex-1 space-y-2">
                <div className="skeleton h-4 w-32 rounded" />
                <div className="skeleton h-3 w-20 rounded" />
              </div>
            </div>
          ))
        ) : history.length === 0 ? (
          <div className="app-card text-center py-10">
            <div className="text-4xl mb-3">🛍️</div>
            <p className="font-bold text-[#111827]">No deals claimed yet</p>
            <p className="text-[12px] text-[#6B7280] mt-1">
              Browse flash deals nearby and save big on your local purchases.
            </p>
            <Link href="/deals" className="btn-primary mt-4 inline-flex justify-center">
              Browse Flash Deals →
            </Link>
          </div>
        ) : (
          history.map((item) => (
            <div key={item.id} className="app-card flex items-center gap-3">
              <div className="w-12 h-12 rounded-2xl bg-[rgba(240,99,46,0.1)] flex items-center justify-center text-2xl">
                🎁
              </div>
              <div className="flex-1 min-w-0">
                <h3 className="font-black text-[14px] text-[#111827] truncate">
                  {item.businessName || 'Local Business'}
                </h3>
                <p className="text-[12px] text-[#F0632E] font-bold">
                  {item.discount ? `${item.discount}% OFF Discount` : 'Claimed Voucher'}
                </p>
                {item.claimedAt?.toDate && (
                  <p className="text-[10px] text-[#9CA3AF] mt-0.5">
                    Claimed on {item.claimedAt.toDate().toLocaleDateString()}
                  </p>
                )}
              </div>
              <span className="pill-badge !text-[9px]">REDEEMED</span>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
