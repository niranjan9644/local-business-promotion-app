// src/app/business/[businessId]/page.tsx
'use client';

import React, { useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import {
  doc,
  getDoc,
  collection,
  query,
  where,
  getDocs,
  addDoc,
  updateDoc,
  increment,
  serverTimestamp,
} from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { getBusinessEmoji } from '@/lib/categories';
import { extractCoords } from '@/lib/geo';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import Footer from '@/components/Footer';
import BottomNav from '@/components/BottomNav';

interface Business {
  name: string;
  category: string;
  address: string;
  lat: number;
  lng: number;
  emoji: string;
  description: string;
  phone: string;
  hours: Record<string, string> | string;
  website: string;
  rating: number;
  reviewCount: number;
}

interface Review {
  id: string;
  authorName: string;
  rating: number;
  text: string;
  createdAt: any;
}

interface Offer {
  id: string;
  title: string;
  discountText: string;
  discount: number;
  expiresAt: any;
  imageEmoji: string;
}

interface InventoryItem {
  id: string;
  name: string;
  price?: number;
  quantity?: number | string;
  inStock?: boolean;
  status?: string;
}

function StarRow({ rating }: { rating: number }) {
  return (
    <div className="flex gap-0.5">
      {[1, 2, 3, 4, 5].map((s) => (
        <span
          key={s}
          className={`text-base ${
            s <= Math.round(rating) ? 'text-[#D4AF37]' : 'text-[#E5E7EB]'
          }`}
        >
          ★
        </span>
      ))}
    </div>
  );
}

export default function BusinessPage() {
  const { businessId } = useParams<{ businessId: string }>();
  const router = useRouter();
  const { user, profile } = useAuth();

  const [biz, setBiz] = useState<Business | null>(null);
  const [reviews, setReviews] = useState<Review[]>([]);
  const [offers, setOffers] = useState<Offer[]>([]);
  const [inventory, setInventory] = useState<InventoryItem[]>([]);
  const [tab, setTab] = useState<'info' | 'deals' | 'catalog' | 'reviews'>('info');
  const [loading, setLoading] = useState(true);

  // Review submission state
  const [showReviewForm, setShowReviewForm] = useState(false);
  const [reviewRating, setReviewRating] = useState(5);
  const [reviewText, setReviewText] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);
  const [reviewError, setReviewError] = useState('');

  useEffect(() => {
    const applyLoadedData = (
      d: any | null,
      rawReviews: any[],
      rawOffers: any[],
      rawInv: any[]
    ) => {
      const loadedReviews = rawReviews
        .map((r) => ({ ...r } as Review))
        .sort(
          (a, b) =>
            (b.createdAt?.toMillis?.() ?? (typeof b.createdAt === 'number' ? b.createdAt : 0)) -
            (a.createdAt?.toMillis?.() ?? (typeof a.createdAt === 'number' ? a.createdAt : 0))
        );
      setReviews(loadedReviews);

      if (d) {
        const coords = extractCoords(d) || { lat: 0, lng: 0 };
        const avgFromReviews =
          loadedReviews.length > 0
            ? loadedReviews.reduce((acc, r) => acc + Number(r.rating || 0), 0) /
              loadedReviews.length
            : 0;
        setBiz({
          name: d.name || 'Local Business',
          category: d.category || 'Store',
          address: d.address || d.locality || '',
          lat: coords.lat,
          lng: coords.lng,
          emoji: getBusinessEmoji(d),
          description: d.description || '',
          phone: d.phone || d.phoneNumber || '',
          hours: d.hours || '',
          website: d.website || '',
          rating: Number(d.rating ?? d.ratingAvg ?? avgFromReviews),
          reviewCount: Number(d.reviewCount ?? d.ratingCount ?? loadedReviews.length),
        });
      }

      setOffers(
        rawOffers.map((raw: any) => {
          const disc = Number(raw.discount ?? raw.value ?? 0);
          return {
            id: raw.id,
            title: raw.title || 'Special Deal',
            discountText:
              raw.discountText || (disc > 0 ? `${disc}% OFF` : raw.title || 'Offer'),
            discount: disc,
            expiresAt: raw.expiresAt || raw.endAt,
            imageEmoji: raw.imageEmoji || raw.businessIcon || getBusinessEmoji(raw),
          };
        })
      );

      setInventory(rawInv.map((item: any) => ({ ...item } as InventoryItem)));
    };

    const load = async () => {
      try {
        if (user) {
          const [bizSnap, reviewSnap, offerSnap, invSnap] = await Promise.all([
            getDoc(doc(db, 'businesses', businessId)),
            getDocs(query(collection(db, 'reviews'), where('businessId', '==', businessId))),
            getDocs(query(collection(db, 'offers'), where('businessId', '==', businessId))),
            getDocs(collection(db, 'businesses', businessId, 'inventory')),
          ]);

          applyLoadedData(
            bizSnap.exists() ? bizSnap.data() : null,
            reviewSnap.docs.map((d) => ({ id: d.id, ...d.data() })),
            offerSnap.docs.map((d) => ({ id: d.id, ...d.data() })),
            invSnap.docs.map((d) => ({ id: d.id, ...d.data() }))
          );

          if (bizSnap.exists()) {
            addDoc(collection(db, 'analytics_events'), {
              businessId,
              type: 'view_catalog',
              userId: user.uid,
              createdAt: serverTimestamp(),
            }).catch(() => {});
          }
          return;
        }

        const res = await fetch(`/api/businesses/${encodeURIComponent(businessId)}`);
        if (res.ok) {
          const data = await res.json();
          applyLoadedData(
            data.business || null,
            data.reviews || [],
            data.offers || [],
            data.inventory || []
          );
        }
      } catch (err) {
        console.error('[Storefront Load Error]:', err);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [businessId, user]);

  const handleReviewSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) {
      router.push('/auth/login');
      return;
    }
    if (!reviewText.trim()) return;

    setSubmittingReview(true);
    setReviewError('');
    const authorName =
      profile && `${profile.firstName} ${profile.lastName}`.trim()
        ? `${profile.firstName} ${profile.lastName}`.trim()
        : user.displayName || user.email || 'Customer';

    try {
      const ref = await addDoc(collection(db, 'reviews'), {
        businessId,
        businessName: biz?.name || 'Local Store',
        authorUid: user.uid,
        authorName,
        rating: reviewRating,
        text: reviewText.trim(),
        createdAt: serverTimestamp(),
      });
      await updateDoc(doc(db, 'users', user.uid), { reviewsCount: increment(1) }).catch(() => {});
      setReviews((prev) => [
        {
          id: ref.id,
          authorName,
          rating: reviewRating,
          text: reviewText.trim(),
          createdAt: { toDate: () => new Date() },
        },
        ...prev,
      ]);
      setReviewText('');
      setShowReviewForm(false);
    } catch (err: any) {
      console.error('[Review Submit Error]:', err);
      setReviewError(err?.message || 'Failed to publish review.');
    } finally {
      setSubmittingReview(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
        <Navbar />
        <div className="max-w-7xl mx-auto p-8 w-full space-y-6">
          <div className="skeleton h-48 w-full rounded-3xl" />
          <div className="skeleton h-8 w-1/3 rounded" />
          <div className="skeleton h-4 w-1/2 rounded" />
        </div>
      </div>
    );
  }

  if (!biz) {
    return (
      <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
        <Navbar />
        <div className="max-w-md mx-auto my-20 p-8 text-center bg-white rounded-3xl border border-[#E5E7EB] shadow-sm">
          <span className="text-4xl block mb-3">🏪</span>
          <h2 className="text-xl font-black text-[#111827]">Business Not Found</h2>
          <p className="text-xs text-[#6B7280] mt-2 mb-6">
            This listing could not be found in Firestore.
          </p>
          <Link
            href="/"
            className="px-6 py-3 rounded-2xl bg-[#12122B] text-white font-bold text-xs inline-block"
          >
            ← Back to Home Feed
          </Link>
        </div>
        <Footer />
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav md:pb-0">
      <Navbar />

      {/* Hero Storefront Banner */}
      <div className="navy-header pt-8 pb-10 px-4 sm:px-6 lg:px-8">
        <div className="max-w-7xl mx-auto">
          <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-6">
            <div className="flex items-center gap-5">
              <div className="w-20 h-20 sm:w-24 sm:h-24 rounded-3xl bg-white/10 border border-white/20 flex items-center justify-center text-4xl sm:text-5xl shadow-xl">
                {biz.emoji}
              </div>
              <div className="space-y-1.5">
                <div className="flex items-center gap-2 flex-wrap">
                  <span className="pill-badge !bg-white/20 !text-white">
                    {biz.category.toUpperCase()}
                  </span>
                  {biz.rating > 0 && (
                    <span className="text-xs font-black text-[#D4AF37]">
                      ★ {biz.rating.toFixed(1)} ({reviews.length || biz.reviewCount} reviews)
                    </span>
                  )}
                </div>
                <h1 className="text-2xl sm:text-3xl font-black text-white">{biz.name}</h1>
                {biz.address && (
                  <p className="text-white/75 text-xs sm:text-sm max-w-xl">📍 {biz.address}</p>
                )}
              </div>
            </div>

            <div className="flex items-center gap-3 w-full sm:w-auto">
              <button
                onClick={() => router.push(`/directions/${businessId}`)}
                className="flex-1 sm:flex-none px-5 py-3 rounded-2xl bg-[#F0632E] hover:bg-[#D8521F] text-white text-xs font-black transition-all flex items-center justify-center gap-2"
              >
                <span>🗺️</span> Get Directions →
              </button>
              {biz.phone && (
                <a
                  href={`tel:${biz.phone}`}
                  className="px-4 py-3 rounded-2xl bg-white/10 hover:bg-white/20 border border-white/20 text-white text-xs font-bold transition-colors flex items-center justify-center gap-1.5"
                >
                  <span>📞</span> Call
                </a>
              )}
            </div>
          </div>
        </div>
      </div>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex-1 w-full">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2 space-y-6">
            {/* Tabs */}
            <div className="flex gap-2 border-b border-[#E5E7EB] pb-2 overflow-x-auto no-scrollbar">
              {[
                { key: 'info', label: '🏪 Overview' },
                { key: 'deals', label: `🔥 Deals (${offers.length})` },
                { key: 'catalog', label: `📦 Inventory (${inventory.length})` },
                { key: 'reviews', label: `⭐ Reviews (${reviews.length})` },
              ].map((t) => (
                <button
                  key={t.key}
                  onClick={() => setTab(t.key as any)}
                  className={`px-4 py-2 rounded-xl text-xs font-black whitespace-nowrap transition-all ${
                    tab === t.key
                      ? 'bg-[#12122B] text-white'
                      : 'text-[#6B7280] hover:text-[#111827] hover:bg-white'
                  }`}
                >
                  {t.label}
                </button>
              ))}
            </div>

            {tab === 'info' && (
              <div className="space-y-6">
                <div className="app-card bg-white p-6 space-y-3">
                  <h3 className="font-black text-base text-[#111827]">About {biz.name}</h3>
                  <p className="text-xs sm:text-sm text-[#4B5563] leading-relaxed">
                    {biz.description || 'No description provided by the merchant yet.'}
                  </p>
                </div>

                {biz.hours && (
                  <div className="app-card bg-white p-6 space-y-3">
                    <h3 className="font-black text-base text-[#111827]">🕒 Operating Hours</h3>
                    {typeof biz.hours === 'string' ? (
                      <p className="text-xs sm:text-sm font-semibold text-[#111827]">{biz.hours}</p>
                    ) : (
                      <div className="space-y-2 divide-y divide-[#F3F4F6]">
                        {Object.entries(biz.hours).map(([day, hours]) => (
                          <div key={day} className="flex items-center justify-between pt-2 text-xs">
                            <span className="font-bold text-[#111827]">{day}</span>
                            <span className="font-mono text-[#4B5563]">{hours}</span>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                )}
              </div>
            )}

            {tab === 'deals' && (
              <div className="space-y-4">
                {offers.length === 0 ? (
                  <div className="app-card text-center py-12 bg-white">
                    <span className="text-3xl block mb-2">🏷️</span>
                    <p className="text-sm font-bold text-[#111827]">No active flash deals</p>
                  </div>
                ) : (
                  offers.map((offer) => (
                    <div
                      key={offer.id}
                      className="app-card bg-white p-5 flex items-center justify-between gap-4"
                    >
                      <div className="flex items-center gap-3.5">
                        <div className="navy-icon-tile text-2xl flex-shrink-0">
                          {offer.imageEmoji}
                        </div>
                        <div>
                          <span className="pill-badge !text-[9px]">FLASH DEAL</span>
                          <h4 className="font-black text-base text-[#111827] mt-0.5">
                            {offer.title}
                          </h4>
                          <p className="text-xs font-black text-[#F0632E]">{offer.discountText}</p>
                        </div>
                      </div>
                      <Link
                        href={`/deals/${offer.id}`}
                        className="px-4 py-2 rounded-xl bg-[#F0632E] text-white font-black text-xs hover:bg-[#D8521F] flex-shrink-0"
                      >
                        Claim →
                      </Link>
                    </div>
                  ))
                )}
              </div>
            )}

            {tab === 'catalog' && (
              <div className="space-y-3">
                {inventory.length === 0 ? (
                  <div className="app-card text-center py-12 bg-white">
                    <span className="text-3xl block mb-2">📦</span>
                    <p className="text-sm font-bold text-[#111827]">No inventory items listed yet</p>
                  </div>
                ) : (
                  inventory.map((item) => (
                    <div
                      key={item.id}
                      className="app-card bg-white flex items-center justify-between gap-4"
                    >
                      <div>
                        <p className="font-black text-sm text-[#111827]">{item.name}</p>
                        <p className="text-xs text-[#6B7280] mt-0.5">
                          {item.quantity !== undefined ? `Qty: ${item.quantity}` : ''}{' '}
                          {item.status ? `· ${item.status}` : ''}
                        </p>
                      </div>
                      <div className="text-right">
                        {typeof item.price === 'number' && (
                          <p className="font-black text-sm text-[#F0632E]">₹{item.price}</p>
                        )}
                        <span
                          className={`text-[10px] font-bold ${
                            item.inStock === false ? 'text-[#EF4444]' : 'text-[#10B981]'
                          }`}
                        >
                          {item.inStock === false ? 'Out of Stock' : 'In Stock'}
                        </span>
                      </div>
                    </div>
                  ))
                )}
              </div>
            )}

            {tab === 'reviews' && (
              <div className="space-y-6">
                <div className="app-card bg-white p-6 flex flex-col sm:flex-row items-center justify-between gap-4">
                  <div className="text-center sm:text-left">
                    <span className="text-4xl font-black text-[#111827]">
                      {biz.rating > 0 ? biz.rating.toFixed(1) : '—'}
                    </span>
                    <StarRow rating={biz.rating} />
                    <span className="text-[11px] text-[#6B7280] mt-1 block">
                      {reviews.length} customer reviews
                    </span>
                  </div>
                  <div className="flex gap-2">
                    <button
                      onClick={() => setShowReviewForm(!showReviewForm)}
                      className="px-4 py-2.5 rounded-2xl bg-[#12122B] text-white text-xs font-black"
                    >
                      ✍️ Quick Review
                    </button>
                    <Link
                      href={`/reviews/write/${businessId}`}
                      className="px-4 py-2.5 rounded-2xl bg-[#F0632E] text-white text-xs font-black"
                    >
                      Full Review Page →
                    </Link>
                  </div>
                </div>

                {showReviewForm && (
                  <form
                    onSubmit={handleReviewSubmit}
                    className="app-card bg-white p-6 space-y-4 border-2 border-[#F0632E]/30"
                  >
                    <h4 className="font-black text-sm text-[#111827]">Write a Review</h4>
                    {reviewError && <div className="flash-error text-xs">{reviewError}</div>}
                    <div className="flex gap-2">
                      {[1, 2, 3, 4, 5].map((star) => (
                        <button
                          type="button"
                          key={star}
                          onClick={() => setReviewRating(star)}
                          className={`text-2xl ${
                            star <= reviewRating ? 'text-[#D4AF37]' : 'text-[#D1D5DB]'
                          }`}
                        >
                          ★
                        </button>
                      ))}
                    </div>
                    <textarea
                      rows={3}
                      value={reviewText}
                      onChange={(e) => setReviewText(e.target.value)}
                      placeholder="Share your honest experience…"
                      className="w-full p-3 rounded-xl border border-[#E5E7EB] text-xs text-[#111827] focus:outline-none focus:border-[#F0632E]"
                      required
                    />
                    <button
                      type="submit"
                      disabled={submittingReview}
                      className="px-6 py-2.5 rounded-xl bg-[#F0632E] text-white font-black text-xs disabled:opacity-50"
                    >
                      {submittingReview ? 'Submitting…' : 'Post Review'}
                    </button>
                  </form>
                )}

                <div className="space-y-3">
                  {reviews.length === 0 ? (
                    <div className="app-card text-center py-10 bg-white">
                      <p className="text-xs text-[#6B7280]">No reviews yet. Be the first to review!</p>
                    </div>
                  ) : (
                    reviews.map((r) => (
                      <div key={r.id} className="app-card bg-white p-5 space-y-2">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2">
                            <div className="w-8 h-8 rounded-full bg-[#12122B] text-white flex items-center justify-center font-bold text-xs">
                              {(r.authorName || 'U')[0].toUpperCase()}
                            </div>
                            <span className="font-bold text-xs text-[#111827]">
                              {r.authorName || 'Customer'}
                            </span>
                          </div>
                          <StarRow rating={r.rating} />
                        </div>
                        <p className="text-xs sm:text-sm text-[#4B5563] pl-10">{r.text}</p>
                      </div>
                    ))
                  )}
                </div>
              </div>
            )}
          </div>

          <div className="space-y-6">
            <div className="app-card bg-white p-6 space-y-5 sticky top-24">
              <h3 className="font-black text-sm text-[#111827] uppercase tracking-wider">
                Store Information
              </h3>
              <div className="space-y-3 text-xs">
                {biz.address && (
                  <div className="flex items-start gap-3">
                    <span className="text-base">📍</span>
                    <div>
                      <p className="font-bold text-[#111827]">Address</p>
                      <p className="text-[#6B7280]">{biz.address}</p>
                    </div>
                  </div>
                )}
                {biz.phone && (
                  <div className="flex items-start gap-3">
                    <span className="text-base">📞</span>
                    <div>
                      <p className="font-bold text-[#111827]">Phone</p>
                      <a href={`tel:${biz.phone}`} className="text-[#F0632E] font-bold">
                        {biz.phone}
                      </a>
                    </div>
                  </div>
                )}
                {biz.website && (
                  <div className="flex items-start gap-3">
                    <span className="text-base">🌐</span>
                    <div>
                      <p className="font-bold text-[#111827]">Website</p>
                      <a
                        href={biz.website}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="text-[#3B82F6] font-bold hover:underline break-all"
                      >
                        {biz.website}
                      </a>
                    </div>
                  </div>
                )}
              </div>

              <div className="pt-4 border-t border-[#F3F4F6] space-y-2">
                <button
                  onClick={() => router.push(`/directions/${businessId}`)}
                  className="w-full py-3 rounded-2xl bg-[#12122B] text-white font-black text-xs"
                >
                  🗺️ Get Directions
                </button>
                <Link
                  href={`/reviews/write/${businessId}`}
                  className="w-full py-3 rounded-2xl bg-[#F3F4F6] text-[#111827] font-bold text-xs flex items-center justify-center"
                >
                  ⭐ Write a Review
                </Link>
              </div>
            </div>
          </div>
        </div>
      </main>

      <Footer />
      <BottomNav />
    </div>
  );
}
