'use client';

import React, { useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { addDoc, collection, serverTimestamp, doc, updateDoc, increment } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';

export default function WriteReviewPage() {
  const { businessId } = useParams<{ businessId: string }>();
  const router = useRouter();
  const { user, profile } = useAuth();

  const [rating, setRating] = useState(0);
  const [hovered, setHovered] = useState(0);
  const [text, setText] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) { router.push('/auth/login'); return; }
    if (rating === 0) { setError('Please select a star rating.'); return; }
    if (!text.trim()) { setError('Please write your review.'); return; }
    setError('');
    setLoading(true);
    try {
      await addDoc(collection(db, 'reviews'), {
        businessId,
        authorUid: user.uid,
        authorName: profile ? `${profile.firstName} ${profile.lastName}`.trim() : (user.displayName ?? user.email ?? 'Customer'),
        rating,
        text: text.trim(),
        createdAt: serverTimestamp(),
      });
      // Increment user review count
      await updateDoc(doc(db, 'users', user.uid), { reviewsCount: increment(1) });
      setSuccess(true);
    } catch (err: any) {
      setError(err?.message ?? 'Could not submit review.');
    } finally {
      setLoading(false);
    }
  };

  if (success) {
    return (
      <div className="min-h-screen bg-[#FBF7F0] flex flex-col items-center justify-center px-8 text-center">
        <div className="text-5xl mb-4">⭐</div>
        <h2 className="font-black text-[22px]">Review Submitted!</h2>
        <p className="text-[13px] text-[#6B7280] mt-2 mb-5">Thank you for helping the community!</p>
        <button onClick={() => router.push(`/business/${businessId}`)} className="btn-primary">Back to Business →</button>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#FBF7F0]">
      <div className="navy-header px-5 pt-12 pb-5">
        <div className="flex items-center gap-3">
          <button onClick={() => router.back()} className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white">←</button>
          <h1 className="text-white font-black text-[17px]">Write a Review</h1>
        </div>
      </div>

      <form onSubmit={submit} className="px-4 py-6 space-y-5">
        {error && <div className="flash-error">{error}</div>}

        <div className="app-card text-center">
          <p className="text-[12px] font-bold text-[#6B7280] mb-3">How was your experience?</p>
          <div className="flex justify-center gap-2">
            {[1,2,3,4,5].map((s) => (
              <button
                type="button"
                key={s}
                onMouseEnter={() => setHovered(s)}
                onMouseLeave={() => setHovered(0)}
                onClick={() => setRating(s)}
                className="text-[36px] transition-transform hover:scale-125"
              >
                <span className={s <= (hovered || rating) ? 'text-[#D4AF37]' : 'text-[#E5E7EB]'}>★</span>
              </button>
            ))}
          </div>
          <p className="text-[12px] font-bold text-[#6B7280] mt-2">
            {rating === 0 ? 'Tap a star' : rating === 5 ? '😍 Excellent!' : rating >= 4 ? '😊 Good!' : rating >= 3 ? '😐 Average' : rating >= 2 ? '😕 Poor' : '😞 Very Poor'}
          </p>
        </div>

        <div>
          <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Your Review</label>
          <textarea
            value={text}
            onChange={(e) => setText(e.target.value)}
            placeholder="Share your honest experience with this business…"
            rows={5}
            required
            className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E] resize-none"
          />
          <p className="text-[11px] text-[#9CA3AF] mt-1 text-right">{text.length}/500</p>
        </div>

        <button type="submit" className="btn-primary" disabled={loading || rating === 0}>
          {loading ? 'Submitting…' : '⭐ Submit Review'}
        </button>
      </form>
    </div>
  );
}
