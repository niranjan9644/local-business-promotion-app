// src/app/deals/[offerId]/page.tsx
'use client';

import React, { useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import {
  doc,
  getDoc,
  getDocs,
  addDoc,
  collection,
  query,
  where,
  serverTimestamp,
  updateDoc,
  increment,
} from 'firebase/firestore';
import QRCode from 'qrcode';
import { db } from '@/lib/firebase';
import { getBusinessEmoji } from '@/lib/categories';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import Footer from '@/components/Footer';
import BottomNav from '@/components/BottomNav';

interface Offer {
  title: string;
  businessName: string;
  businessId: string;
  category: string;
  discountText: string;
  description: string;
  termsAndConditions: string;
  expiresAt: any;
  imageEmoji: string;
  discount: number;
  promoCode?: string;
  minPurchase?: number | null;
}

function getExpiryMillis(exp: any): number {
  if (!exp) return Infinity;
  if (typeof exp.toMillis === 'function') return exp.toMillis();
  if (typeof exp.toDate === 'function') return exp.toDate().getTime();
  if (exp.seconds) return exp.seconds * 1000;
  if (exp instanceof Date) return exp.getTime();
  if (typeof exp === 'number') return exp;
  if (typeof exp === 'string') {
    const t = Date.parse(exp);
    if (!isNaN(t)) return t;
  }
  return Infinity;
}

function Countdown({ expiresAt }: { expiresAt: any }) {
  const [parts, setParts] = useState({ h: 0, m: 0, s: 0 });

  useEffect(() => {
    const calc = () => {
      const expMs = getExpiryMillis(expiresAt);
      if (expMs === Infinity) return;
      const diff = expMs - Date.now();
      if (diff <= 0) return;
      setParts({
        h: Math.floor(diff / 3600000),
        m: Math.floor((diff % 3600000) / 60000),
        s: Math.floor((diff % 60000) / 1000),
      });
    };
    calc();
    const id = setInterval(calc, 1000);
    return () => clearInterval(id);
  }, [expiresAt]);

  return (
    <div className="flex gap-3 mt-3">
      {[
        { v: parts.h, l: 'HOURS' },
        { v: parts.m, l: 'MINUTES' },
        { v: parts.s, l: 'SECONDS' },
      ].map(({ v, l }) => (
        <div key={l} className="flex-1 bg-[#12122B] text-white rounded-2xl py-3 text-center shadow-md">
          <p className="text-white font-black text-2xl sm:text-3xl tracking-tight">
            {String(v).padStart(2, '0')}
          </p>
          <p className="text-white/40 text-[9px] font-black tracking-wider mt-0.5">{l}</p>
        </div>
      ))}
    </div>
  );
}

export default function DealDetailPage() {
  const { offerId } = useParams<{ offerId: string }>();
  const router = useRouter();
  const { user, refreshProfile } = useAuth();

  const [offer, setOffer] = useState<Offer | null>(null);
  const [loading, setLoading] = useState(true);
  const [claiming, setClaiming] = useState(false);
  const [redemptionId, setRedemptionId] = useState<string | null>(null);
  const [qrDataUrl, setQrDataUrl] = useState<string>('');
  const [copiedCode, setCopiedCode] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const applyRaw = (raw: any) => {
      const disc = Number(raw.discount ?? raw.value ?? 0);
      setOffer({
        title: raw.title || 'Flash Deal',
        businessName: raw.businessName || raw.name || 'Local Store',
        businessId: raw.businessId || '',
        category: raw.category || raw.businessCategory || 'Food',
        discountText:
          raw.discountText || (disc > 0 ? `${disc}% OFF` : raw.title || 'Special Offer'),
        description: raw.description || '',
        termsAndConditions: raw.termsAndConditions || '',
        expiresAt: raw.expiresAt || raw.endAt,
        imageEmoji: raw.imageEmoji || raw.businessIcon || getBusinessEmoji(raw),
        discount: disc,
        promoCode: raw.promoCode || '',
        minPurchase: raw.minPurchase ?? null,
      });
    };

    const loadOffer = async () => {
      try {
        if (user) {
          const snap = await getDoc(doc(db, 'offers', offerId));
          if (snap.exists()) {
            applyRaw(snap.data());
            return;
          }
          setError('Deal not found or expired.');
          return;
        }
        const res = await fetch('/api/offers');
        if (res.ok) {
          const data = await res.json();
          const match = (data.offers || []).find((o: any) => o.id === offerId);
          if (match) {
            applyRaw(match);
            return;
          }
        }
        setError('Deal not found or expired.');
      } catch (err) {
        console.error('[Deal Load Error]:', err);
        setError('Could not load deal details.');
      } finally {
        setLoading(false);
      }
    };

    loadOffer();
  }, [offerId, user]);

  // Check if user already claimed this immutable redemption
  useEffect(() => {
    if (!user || !offerId) return;
    getDocs(
      query(
        collection(db, 'redemptions'),
        where('userId', '==', user.uid),
        where('offerId', '==', offerId)
      )
    )
      .then(async (snap) => {
        if (!snap.empty) {
          const rId = snap.docs[0].id;
          setRedemptionId(rId);
          const payload = `lb_redeem://${offerId}/${user.uid}/${rId}`;
          const url = await QRCode.toDataURL(payload, { width: 220, margin: 1 });
          setQrDataUrl(url);
        }
      })
      .catch(() => {});
  }, [user, offerId]);

  const claimDeal = async () => {
    if (!user) {
      router.push('/auth/login');
      return;
    }
    if (!offer || redemptionId) return;
    setClaiming(true);
    setError('');

    try {
      // Create immutable redemption document (create-once per firestore.rules)
      const redemptionRef = await addDoc(collection(db, 'redemptions'), {
        offerId,
        userId: user.uid,
        userName: user.displayName || user.email || 'Customer',
        businessId: offer.businessId,
        businessName: offer.businessName,
        claimedAt: serverTimestamp(),
        discount: offer.discount,
        status: 'claimed',
      });

      // Record analytics event for the merchant
      if (offer.businessId) {
        addDoc(collection(db, 'analytics_events'), {
          businessId: offer.businessId,
          offerId,
          type: 'coupon_redeemed',
          userId: user.uid,
          createdAt: serverTimestamp(),
        }).catch(() => {});
      }

      // Increment user loyalty points (+10 per claim)
      await updateDoc(doc(db, 'users', user.uid), {
        loyaltyPoints: increment(10),
        dealsUsed: increment(1),
      });

      // Create user notification
      addDoc(collection(db, 'users', user.uid, 'notifications'), {
        title: `Voucher Claimed: ${offer.businessName}`,
        body: `${offer.discountText} is ready in your Loyalty Wallet (+10 pts).`,
        type: 'redemption',
        read: false,
        createdAt: serverTimestamp(),
      }).catch(() => {});

      const payload = `lb_redeem://${offerId}/${user.uid}/${redemptionRef.id}`;
      const url = await QRCode.toDataURL(payload, { width: 220, margin: 1 });
      setQrDataUrl(url);
      setRedemptionId(redemptionRef.id);
      await refreshProfile();
    } catch (err: any) {
      console.error('[Claim Deal Error]:', err);
      setError(err?.message ?? 'Could not claim deal. Please try again.');
    } finally {
      setClaiming(false);
    }
  };

  const displayCode = offer?.promoCode || offerId.slice(0, 8).toUpperCase();

  const copyPromoCode = () => {
    navigator.clipboard.writeText(displayCode);
    setCopiedCode(true);
    setTimeout(() => setCopiedCode(false), 3000);
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
        <Navbar />
        <div className="max-w-4xl mx-auto p-8 w-full space-y-4">
          <div className="skeleton h-48 w-full rounded-3xl" />
          <div className="skeleton h-8 w-1/3 rounded" />
          <div className="skeleton h-4 w-1/2 rounded" />
        </div>
      </div>
    );
  }

  if (!offer) {
    return (
      <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
        <Navbar />
        <div className="max-w-md mx-auto my-20 p-8 text-center bg-white rounded-3xl border border-[#E5E7EB] shadow-sm">
          <span className="text-4xl block mb-3">🏷️</span>
          <h2 className="text-xl font-black text-[#111827]">Deal Unavailable</h2>
          <p className="text-xs text-[#6B7280] mt-2 mb-6">
            {error || 'This offer is expired or no longer valid.'}
          </p>
          <Link
            href="/deals"
            className="px-6 py-3 rounded-2xl bg-[#12122B] text-white font-bold text-xs inline-block"
          >
            ← Browse Other Flash Deals
          </Link>
        </div>
        <Footer />
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav md:pb-0">
      <Navbar />

      <main className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex-1 w-full">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2 space-y-6">
            <div className="app-card bg-white p-6 sm:p-8 space-y-6 border border-[#E5E7EB]">
              <div className="flex items-start justify-between gap-4">
                <div className="flex items-center gap-4">
                  <div className="w-16 h-16 rounded-2xl bg-gradient-to-tr from-[#12122B] to-[#1A1A3D] flex items-center justify-center text-3xl shadow-md flex-shrink-0">
                    {offer.imageEmoji}
                  </div>
                  <div>
                    <span className="pill-badge !text-[9px]">{offer.category.toUpperCase()}</span>
                    <h1 className="text-xl sm:text-2xl font-black text-[#111827] mt-1">
                      {offer.title}
                    </h1>
                    {offer.businessId && (
                      <Link
                        href={`/business/${offer.businessId}`}
                        className="text-xs font-black text-[#F0632E] hover:underline block mt-0.5"
                      >
                        🏪 {offer.businessName} →
                      </Link>
                    )}
                  </div>
                </div>
              </div>

              <div className="p-4 rounded-2xl bg-[rgba(240,99,46,0.08)] border border-[#F0632E]/20 flex items-center justify-between">
                <div>
                  <span className="text-[10px] font-black uppercase tracking-wider text-[#F0632E]">
                    Flash Deal Voucher
                  </span>
                  <p className="text-2xl sm:text-3xl font-black text-[#F0632E]">
                    {offer.discountText}
                  </p>
                </div>
                {offer.minPurchase ? (
                  <div className="text-right">
                    <span className="text-[10px] text-[#6B7280] font-bold block">Min. Purchase</span>
                    <span className="text-sm font-black text-[#111827]">₹{offer.minPurchase}</span>
                  </div>
                ) : null}
              </div>

              {offer.expiresAt && (
                <div>
                  <p className="text-xs font-black text-[#6B7280] uppercase tracking-wider">
                    ⏰ Time Remaining
                  </p>
                  <Countdown expiresAt={offer.expiresAt} />
                </div>
              )}

              {offer.description && (
                <div className="space-y-2 pt-2 border-t border-[#F3F4F6]">
                  <h3 className="font-black text-sm text-[#111827]">Offer Details</h3>
                  <p className="text-xs sm:text-sm text-[#4B5563] leading-relaxed">
                    {offer.description}
                  </p>
                </div>
              )}

              {offer.termsAndConditions && (
                <div className="space-y-2 pt-2 border-t border-[#F3F4F6]">
                  <h3 className="font-black text-sm text-[#111827]">Terms &amp; Conditions</h3>
                  <p className="text-xs text-[#6B7280] leading-relaxed bg-[#F9FAFB] p-4 rounded-2xl border border-[#E5E7EB]">
                    {offer.termsAndConditions}
                  </p>
                </div>
              )}
            </div>
          </div>

          <div className="space-y-6">
            <div className="app-card bg-white p-6 space-y-5 sticky top-24 border border-[#E5E7EB] shadow-lg">
              <div className="flex items-center justify-between border-b border-[#F3F4F6] pb-3">
                <span className="text-xs font-black text-[#111827] uppercase tracking-wider">
                  Voucher Status
                </span>
                <span className="text-xs font-bold text-[#D4AF37]">⭐ +10 Loyalty pts</span>
              </div>

              {error && <div className="flash-error text-xs">{error}</div>}

              {redemptionId ? (
                <div className="space-y-4 text-center">
                  <div className="w-12 h-12 rounded-full bg-[#10B981]/15 text-[#10B981] flex items-center justify-center text-2xl mx-auto">
                    ✓
                  </div>
                  <div>
                    <h3 className="font-black text-base text-[#111827]">Voucher Claimed!</h3>
                    <p className="text-xs text-[#6B7280] mt-1">
                      Present this QR code or promo code at {offer.businessName}.
                    </p>
                  </div>

                  {qrDataUrl && (
                    <div className="flex justify-center p-3 bg-white rounded-2xl border border-[#E5E7EB]">
                      <img src={qrDataUrl} alt="Voucher QR Code" className="w-44 h-44" />
                    </div>
                  )}

                  <div className="p-3 rounded-2xl bg-[#F9FAFB] border-2 border-dashed border-[#F0632E] flex items-center justify-between">
                    <span className="font-mono font-black text-lg text-[#F0632E] tracking-wider">
                      {displayCode}
                    </span>
                    <button
                      onClick={copyPromoCode}
                      className="px-3 py-1.5 rounded-xl bg-[#F0632E] text-white text-xs font-bold hover:bg-[#D8521F]"
                    >
                      {copiedCode ? 'Copied! ✓' : 'Copy'}
                    </button>
                  </div>

                  {offer.businessId && (
                    <Link
                      href={`/directions/${offer.businessId}`}
                      className="w-full py-3 rounded-2xl bg-[#12122B] text-white font-black text-xs hover:bg-[#1A1A3D] transition-colors flex items-center justify-center gap-2"
                    >
                      <span>🗺️</span> Get Directions
                    </Link>
                  )}
                </div>
              ) : (
                <div className="space-y-4">
                  <button
                    onClick={claimDeal}
                    disabled={claiming}
                    className="btn-primary w-full py-4 text-sm font-black"
                  >
                    {claiming ? 'Generating Voucher…' : 'Redeem Voucher Now'}
                  </button>
                  <p className="text-[11px] text-[#9CA3AF] text-center">
                    Creates an immutable redemption voucher · Earns 10 loyalty pts
                  </p>

                  {offer.businessId && (
                    <div className="pt-4 border-t border-[#F3F4F6] space-y-2">
                      <Link
                        href={`/directions/${offer.businessId}`}
                        className="w-full py-2.5 rounded-xl bg-[#F3F4F6] text-[#4B5563] font-bold text-xs hover:bg-[#E5E7EB] transition-colors flex items-center justify-center gap-2"
                      >
                        <span>🗺️</span> Get Directions to Store
                      </Link>
                      <Link
                        href={`/business/${offer.businessId}`}
                        className="w-full py-2.5 rounded-xl bg-white border border-[#E5E7EB] text-[#12122B] font-bold text-xs hover:bg-[#F9FAFB] transition-colors flex items-center justify-center gap-2"
                      >
                        <span>🏪</span> View Storefront
                      </Link>
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>
      </main>

      <Footer />
      <BottomNav />
    </div>
  );
}
