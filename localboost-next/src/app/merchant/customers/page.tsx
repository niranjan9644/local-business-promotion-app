'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { collection, query, where, getDocs } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';

interface CustomerRecord {
  userId: string;
  userName?: string;
  userEmail?: string;
  totalClaims: number;
  lastClaimedAt?: any;
}

export default function MerchantCustomersPage() {
  const router = useRouter();
  const { user } = useAuth();
  const [customers, setCustomers] = useState<CustomerRecord[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!user) {
      router.push('/auth/login');
      return;
    }

    const loadCustomers = async () => {
      try {
        const snap = await getDocs(
          query(collection(db, 'redemptions'), where('businessId', '==', user.uid))
        );

        const customerMap: Record<string, CustomerRecord> = {};

        snap.docs.forEach((docSnap) => {
          const data = docSnap.data();
          const uid = data.userId || 'anonymous';
          if (!customerMap[uid]) {
            customerMap[uid] = {
              userId: uid,
              userName: data.userName || `Customer #${uid.slice(0, 5)}`,
              userEmail: data.userEmail || 'Local Shopper',
              totalClaims: 0,
              lastClaimedAt: data.claimedAt,
            };
          }
          customerMap[uid].totalClaims += 1;
        });

        setCustomers(Object.values(customerMap));
      } catch (err) {
        console.error('Error loading customers:', err);
      } finally {
        setLoading(false);
      }
    };

    loadCustomers();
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
            <h1 className="text-white font-black text-[18px]">Customer Roster</h1>
            <p className="text-white/60 text-[11px]">Repeat shoppers & loyalty users</p>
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
                <div className="skeleton h-3 w-24 rounded" />
              </div>
            </div>
          ))
        ) : customers.length === 0 ? (
          <div className="app-card text-center py-10">
            <div className="text-4xl mb-3">👥</div>
            <p className="font-bold text-[#111827]">No customers recorded yet</p>
            <p className="text-[12px] text-[#6B7280] mt-1">
              Customers who claim or redeem your flash deals will appear here automatically.
            </p>
          </div>
        ) : (
          customers.map((c) => (
            <div key={c.userId} className="app-card flex items-center gap-3">
              <div className="w-12 h-12 rounded-2xl bg-[#12122B] text-white flex items-center justify-center font-black text-lg">
                {c.userName ? c.userName[0].toUpperCase() : '👤'}
              </div>
              <div className="flex-1 min-w-0">
                <h3 className="font-black text-[14px] text-[#111827] truncate">{c.userName}</h3>
                <p className="text-[11px] text-[#6B7280] truncate">{c.userEmail}</p>
              </div>
              <div className="text-right">
                <span className="pill-badge">{c.totalClaims} Deals Claimed</span>
                <p className="text-[10px] text-[#10B981] font-bold mt-1">Active Patron</p>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
