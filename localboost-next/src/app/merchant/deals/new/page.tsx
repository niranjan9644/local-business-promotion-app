'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import {
  collection,
  addDoc,
  getDoc,
  doc,
  serverTimestamp,
  Timestamp,
} from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

const CATEGORY_OPTIONS = [
  { v: 'Food', l: '🍴 Food' },
  { v: 'Cafe', l: '☕ Cafe' },
  { v: 'Shops', l: '🛍️ Shops' },
  { v: 'Health', l: '🏥 Health' },
  { v: 'Services', l: '✂️ Services' },
];

const EMOJI_OPTIONS = ['☕', '🍴', '🛍️', '✂️', '🏥', '🍕', '🔥', '🎉', '🏪', '🎁'];

export default function NewDealPage() {
  const router = useRouter();
  const { user, profile, loading: authLoading } = useAuth();

  const [businessName, setBusinessName] = useState('');
  const [title, setTitle] = useState('');
  const [discountText, setDiscountText] = useState('');
  const [discount, setDiscount] = useState(20);
  const [promoCode, setPromoCode] = useState('');
  const [category, setCategory] = useState('Food');
  const [description, setDescription] = useState('');
  const [termsAndConditions, setTermsAndConditions] = useState(
    'Show the voucher QR code or promo code at checkout.'
  );
  const [minPurchase, setMinPurchase] = useState('');
  const [imageEmoji, setImageEmoji] = useState('🔥');
  const [expiryHours, setExpiryHours] = useState(24);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }
    getDoc(doc(db, 'businesses', user.uid))
      .then((snap) => {
        if (snap.exists()) {
          const d = snap.data();
          setBusinessName(d.name || '');
          if (d.category) setCategory(d.category);
        }
      })
      .catch(() => {});
  }, [user, authLoading, router]);

  const createDeal = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) {
      router.push('/auth/login');
      return;
    }
    if (!title.trim()) {
      setError('Deal title is required.');
      return;
    }
    setError('');
    setLoading(true);

    try {
      const expiresAt = Timestamp.fromDate(new Date(Date.now() + expiryHours * 3600 * 1000));
      const resolvedBizName =
        businessName.trim() ||
        (profile?.firstName ? `${profile.firstName}'s Business` : 'Local Business');

      await addDoc(collection(db, 'offers'), {
        title: title.trim(),
        discountText: discountText.trim() || `${discount}% OFF`,
        discount,
        value: discount,
        type: 'percent_off',
        promoCode: promoCode.trim().toUpperCase(),
        category,
        businessCategory: category,
        description: description.trim(),
        termsAndConditions: termsAndConditions.trim(),
        minPurchase: minPurchase ? parseInt(minPurchase, 10) : null,
        imageEmoji,
        businessIcon: imageEmoji,
        businessId: user.uid,
        businessName: resolvedBizName,
        expiresAt,
        endAt: expiresAt,
        createdAt: serverTimestamp(),
        isActive: true,
        status: 'active',
      });
      setSuccess(true);
    } catch (err: any) {
      setError(err?.message ?? 'Failed to create flash deal.');
    } finally {
      setLoading(false);
    }
  };

  if (success) {
    return (
      <div className="min-h-screen bg-[#FBF7F0] flex flex-col items-center justify-center px-8 text-center">
        <div className="w-20 h-20 bg-[rgba(16,185,129,0.15)] rounded-full flex items-center justify-center text-4xl mb-5">
          ✅
        </div>
        <h2 className="font-black text-[22px] text-[#111827]">Flash Deal Published!</h2>
        <p className="text-[13px] text-[#6B7280] mt-2 mb-5">
          Your offer is now live in Firestore /offers and visible on the Deals Feed.
        </p>
        <button onClick={() => router.push('/merchant/dashboard')} className="btn-primary max-w-xs">
          Back to Dashboard →
        </button>
        <button
          onClick={() => {
            setSuccess(false);
            setTitle('');
            setDiscountText('');
            setDescription('');
          }}
          className="mt-3 text-[13px] font-bold text-[#F0632E]"
        >
          Create Another Deal
        </button>
      </div>
    );
  }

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
          <h1 className="text-white font-black text-[18px]">Create Flash Deal</h1>
        </div>
      </div>

      <form onSubmit={createDeal} className="max-w-2xl mx-auto px-4 py-5 space-y-4">
        {error && <div className="flash-error">{error}</div>}

        <div>
          <label className="block text-[12px] font-bold text-[#6B7280] mb-2">Deal Icon</label>
          <div className="flex flex-wrap gap-2">
            {EMOJI_OPTIONS.map((e) => (
              <button
                type="button"
                key={e}
                onClick={() => setImageEmoji(e)}
                className={`w-10 h-10 rounded-xl text-xl transition-all ${
                  imageEmoji === e
                    ? 'bg-[#F0632E] shadow-md scale-110'
                    : 'bg-white border border-[#E5E7EB]'
                }`}
              >
                {e}
              </button>
            ))}
          </div>
        </div>

        <div>
          <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Deal Title *</label>
          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="e.g. 20% OFF Artisan Coffee"
            required
            className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          <div>
            <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Discount %</label>
            <input
              type="number"
              value={discount}
              onChange={(e) => setDiscount(parseInt(e.target.value || '0', 10))}
              min={1}
              max={99}
              className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
            />
          </div>
          <div>
            <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Offer Headline</label>
            <input
              type="text"
              value={discountText}
              onChange={(e) => setDiscountText(e.target.value)}
              placeholder={`${discount}% OFF`}
              className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
            />
          </div>
          <div>
            <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
              Promo Code (Optional)
            </label>
            <input
              type="text"
              value={promoCode}
              onChange={(e) => setPromoCode(e.target.value)}
              placeholder="e.g. BREW20"
              className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm uppercase outline-none focus:border-[#F0632E]"
            />
          </div>
        </div>

        <div>
          <label className="block text-[12px] font-bold text-[#6B7280] mb-2">Category</label>
          <div className="flex flex-wrap gap-2">
            {CATEGORY_OPTIONS.map((c) => (
              <button
                type="button"
                key={c.v}
                onClick={() => setCategory(c.v)}
                className={`cat-pill ${category === c.v ? 'active' : ''}`}
              >
                {c.l}
              </button>
            ))}
          </div>
        </div>

        <div>
          <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Description</label>
          <textarea
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Describe this offer in detail…"
            rows={3}
            className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E] resize-none"
          />
        </div>

        <div className="flex gap-3">
          <div className="flex-1">
            <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
              Min. Purchase (₹)
            </label>
            <input
              type="number"
              value={minPurchase}
              onChange={(e) => setMinPurchase(e.target.value)}
              placeholder="Optional"
              className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
            />
          </div>
          <div className="flex-1">
            <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
              Valid for (hours)
            </label>
            <input
              type="number"
              value={expiryHours}
              onChange={(e) => setExpiryHours(parseInt(e.target.value || '24', 10))}
              min={1}
              max={720}
              className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
            />
          </div>
        </div>

        <button type="submit" className="btn-primary" disabled={loading}>
          {loading ? 'Publishing…' : 'Publish Campaign 🚀'}
        </button>
      </form>

      <BottomNav />
    </div>
  );
}
