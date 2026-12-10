'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { doc, getDoc, updateDoc, setDoc, serverTimestamp } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

const PLANS = [
  {
    name: 'Free',
    price: '₹0',
    period: '/month',
    icon: '🌱',
    features: ['1 active flash deal', 'Basic analytics', 'Map listing', 'QR validation'],
    color: '#6B7280',
  },
  {
    name: 'Growth',
    price: '₹999',
    period: '/month',
    icon: '🚀',
    features: [
      '10 active flash deals',
      'Full analytics dashboard',
      'Priority category placement',
      'Weekly payout ledger',
    ],
    color: '#F0632E',
  },
  {
    name: 'PRO',
    price: '₹2,499',
    period: '/month',
    icon: '💎',
    features: [
      'Unlimited flash deals',
      'Real-time event insights',
      'Featured deal placement',
      'QR scanner + loyalty tools',
    ],
    color: '#D4AF37',
    badge: '⭐ Most Popular',
  },
];

export default function SubscriptionsPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();
  const [currentPlan, setCurrentPlan] = useState<string>('Free');
  const [updatingPlan, setUpdatingPlan] = useState<string | null>(null);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }
    getDoc(doc(db, 'businesses', user.uid))
      .then((snap) => {
        if (snap.exists() && snap.data().subscriptionPlan) {
          setCurrentPlan(snap.data().subscriptionPlan);
        }
      })
      .catch(() => {});
  }, [user, authLoading, router]);

  const handleSelectPlan = async (planName: string) => {
    if (!user || planName === currentPlan) return;
    setUpdatingPlan(planName);
    setError('');
    setMessage('');

    try {
      const bizRef = doc(db, 'businesses', user.uid);
      const snap = await getDoc(bizRef);
      if (snap.exists()) {
        await updateDoc(bizRef, {
          subscriptionPlan: planName,
          subscriptionUpdatedAt: serverTimestamp(),
        });
      } else {
        await setDoc(bizRef, {
          ownerUid: user.uid,
          name: user.displayName ? `${user.displayName}'s Business` : 'My Business',
          category: 'Food',
          subscriptionPlan: planName,
          subscriptionUpdatedAt: serverTimestamp(),
          createdAt: serverTimestamp(),
        });
      }
      setCurrentPlan(planName);
      setMessage(`Plan updated to ${planName}!`);
    } catch (err: any) {
      setError(err?.message || 'Failed to update subscription plan.');
    } finally {
      setUpdatingPlan(null);
    }
  };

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
            <h1 className="text-white font-black text-[18px]">Merchant Subscription Plans</h1>
            <p className="text-white/60 text-[11px]">
              Compare tiers and upgrade your business account
            </p>
          </div>
        </div>
      </div>

      <div className="max-w-3xl mx-auto px-4 py-6 space-y-4">
        {message && <div className="flash-success">{message}</div>}
        {error && <div className="flash-error">{error}</div>}

        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {PLANS.map((plan) => {
            const isActive = currentPlan.toLowerCase() === plan.name.toLowerCase();
            return (
              <div
                key={plan.name}
                className="app-card relative flex flex-col justify-between"
                style={isActive ? { border: `2px solid ${plan.color}` } : {}}
              >
                {plan.badge && (
                  <div className="absolute -top-3 left-1/2 -translate-x-1/2 bg-[#D4AF37] text-[#12122B] text-[10px] font-black px-3 py-1 rounded-full whitespace-nowrap">
                    {plan.badge}
                  </div>
                )}
                <div>
                  <div className="flex items-center gap-3 mb-3">
                    <span className="text-3xl">{plan.icon}</span>
                    <div>
                      <p className="font-black text-[18px] text-[#111827]">{plan.name}</p>
                      <p className="text-[11px] text-[#6B7280]">
                        {isActive ? 'Current plan' : 'Available tier'}
                      </p>
                    </div>
                  </div>
                  <div className="mb-4">
                    <span className="font-black text-[24px]" style={{ color: plan.color }}>
                      {plan.price}
                    </span>
                    <span className="text-[11px] text-[#6B7280]">{plan.period}</span>
                  </div>

                  <div className="space-y-1.5 mb-5">
                    {plan.features.map((f) => (
                      <div key={f} className="flex items-center gap-2">
                        <span className="text-[#10B981] text-sm">✓</span>
                        <span className="text-[12px] text-[#111827]">{f}</span>
                      </div>
                    ))}
                  </div>
                </div>

                <button
                  onClick={() => handleSelectPlan(plan.name)}
                  disabled={isActive || updatingPlan === plan.name}
                  className={`w-full py-3 rounded-xl font-bold text-[13px] transition-colors ${
                    isActive ? 'bg-[#F3F4F6] text-[#6B7280] cursor-default' : 'text-white'
                  }`}
                  style={!isActive ? { background: plan.color } : {}}
                >
                  {isActive
                    ? 'Current Plan'
                    : updatingPlan === plan.name
                    ? 'Updating…'
                    : `Select ${plan.name}`}
                </button>
              </div>
            );
          })}
        </div>
      </div>

      <BottomNav />
    </div>
  );
}
