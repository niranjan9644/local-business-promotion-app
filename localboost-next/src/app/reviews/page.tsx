'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { collection, query, where, getDocs } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';

interface UserReview {
  id: string;
  businessId: string;
  rating: number;
  text: string;
  createdAt: any;
}

export default function MyReviewsPage() {
  const router = useRouter();
  const { user } = useAuth();
  const [reviews, setReviews] = useState<UserReview[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!user) {
      router.push('/auth/login');
      return;
    }

    const loadReviews = async () => {
      try {
        const snap = await getDocs(
          query(collection(db, 'reviews'), where('authorUid', '==', user.uid))
        );
        const list = snap.docs.map((d) => ({ id: d.id, ...d.data() } as UserReview));
        setReviews(list);
      } catch (err) {
        console.error('Error fetching user reviews:', err);
      } finally {
        setLoading(false);
      }
    };

    loadReviews();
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
            <h1 className="text-white font-black text-[18px]">My Reviews</h1>
            <p className="text-white/60 text-[11px]">Your feedback and ratings for local stores</p>
          </div>
        </div>
      </div>

      <div className="px-4 py-4 space-y-3">
        {loading ? (
          Array.from({ length: 3 }).map((_, i) => (
            <div key={i} className="app-card space-y-2">
              <div className="skeleton h-4 w-32 rounded" />
              <div className="skeleton h-3 w-48 rounded" />
            </div>
          ))
        ) : reviews.length === 0 ? (
          <div className="app-card text-center py-10">
            <div className="text-4xl mb-3">⭐</div>
            <p className="font-bold text-[#111827]">No reviews posted yet</p>
            <p className="text-[12px] text-[#6B7280] mt-1">
              Visit local businesses and leave reviews to earn loyalty rewards!
            </p>
            <Link href="/explore" className="btn-primary mt-4 inline-flex justify-center">
              Explore Businesses →
            </Link>
          </div>
        ) : (
          reviews.map((r) => (
            <div key={r.id} className="app-card">
              <div className="flex justify-between items-center mb-1">
                <span className="text-[#D4AF37] font-bold text-sm">
                  {'★'.repeat(r.rating)}{'☆'.repeat(5 - r.rating)}
                </span>
                {r.createdAt?.toDate && (
                  <span className="text-[10px] text-[#9CA3AF]">
                    {r.createdAt.toDate().toLocaleDateString()}
                  </span>
                )}
              </div>
              <p className="text-[13px] text-[#111827] mt-2">{r.text}</p>
              <div className="mt-3 pt-2 border-t border-[#F3F4F6] flex justify-end">
                <Link
                  href={`/business/${r.businessId}`}
                  className="text-[11px] font-bold text-[#F0632E]"
                >
                  View Storefront →
                </Link>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
