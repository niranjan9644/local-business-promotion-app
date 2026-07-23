'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { supabase } from '@/lib/supabase';

import { useAuth } from '@/context/AuthContext';
import { Business, Promotion, Review } from '@/types/database.types';
import { useToast } from '@/components/Providers';

interface PageProps {
  params: { id: string };
}

export default function BusinessDetailPage({ params }: PageProps) {
  const { id } = params;
  const { user, profile } = useAuth();
  const { showToast } = useToast();

  const [business, setBusiness] = useState<Business | null>(null);
  const [promotions, setPromotions] = useState<Promotion[]>([]);
  const [reviews, setReviews] = useState<Review[]>([]);
  const [loading, setLoading] = useState(true);

  // Review form state
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);

  // Bookmark status
  const [isSaved, setIsSaved] = useState(false);
  const [savingBookmark, setSavingBookmark] = useState(false);

  const fetchBusinessData = async () => {
    setLoading(true);
    try {
      // 1. Fetch business details
      const { data: bizData } = await supabase
        .from('businesses')
        .select('*')
        .eq('id', id)
        .single();
      
      if (bizData) setBusiness(bizData as Business);

      // 2. Fetch promotions
      const { data: promoData } = await supabase
        .from('promotions')
        .select('*')
        .eq('business_id', id)
        .eq('is_active', true);
      
      if (promoData) setPromotions(promoData as Promotion[]);

      // 3. Fetch reviews
      const { data: reviewData } = await supabase
        .from('reviews')
        .select('*, profiles(full_name, avatar_url)')
        .eq('business_id', id)
        .order('created_at', { ascending: false });
      
      if (reviewData) setReviews(reviewData as Review[]);

      // 4. Check bookmark status if user logged in
      if (user) {
        const { data: savedData } = await supabase
          .from('saved_businesses')
          .select('*')
          .eq('user_id', user.id)
          .eq('business_id', id)
          .maybeSingle();
        
        setIsSaved(!!savedData);
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBusinessData();

    // Subscribe to new reviews in real-time
    const reviewChannel = supabase
      .channel(`reviews-detail-${id}`)
      .on('postgres_changes', {
        event: 'INSERT',
        schema: 'public',
        table: 'reviews',
        filter: `business_id=eq.${id}`
      }, async (payload) => {
        // Fetch profile detail of the new reviewer
        const { data: userData } = await supabase
          .from('profiles')
          .select('full_name, avatar_url')
          .eq('id', payload.new.user_id)
          .single();

        const newReview: Review = {
          ...(payload.new as Review),
          profiles: userData || { full_name: 'Anonymous', avatar_url: '' }
        };

        setReviews(prev => [newReview, ...prev]);
        
        // Dynamically increment total review counts in local view
        setBusiness(prev => {
          if (!prev) return null;
          const newTotal = prev.total_reviews + 1;
          const newAvg = parseFloat(((prev.rating * prev.total_reviews + payload.new.rating) / newTotal).toFixed(1));
          return {
            ...prev,
            total_reviews: newTotal,
            rating: newAvg
          };
        });
      })
      .subscribe();

    return () => {
      supabase.removeChannel(reviewChannel);
    };
  }, [id, user]);

  const handleBookmarkToggle = async () => {
    if (!user) {
      showToast('Please login to bookmark businesses', 'error');
      return;
    }

    setSavingBookmark(true);
    try {
      if (isSaved) {
        await supabase
          .from('saved_businesses')
          .delete()
          .eq('user_id', user.id)
          .eq('business_id', id);
        
        setIsSaved(false);
        showToast('Removed from saved list', 'info');
      } else {
        await supabase
          .from('saved_businesses')
          .insert({ user_id: user.id, business_id: id });
        
        setIsSaved(true);
        showToast('Saved to your bookmarks!', 'success');
      }
    } catch (err) {
      console.error(err);
      showToast('Failed to bookmark', 'error');
    } finally {
      setSavingBookmark(false);
    }
  };

  const handleReviewSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) {
      showToast('Please login to submit reviews', 'error');
      return;
    }

    setSubmittingReview(true);
    try {
      const { error } = await supabase
        .from('reviews')
        .insert({
          business_id: id,
          user_id: user.id,
          rating,
          comment
        });

      if (error) {
        showToast(error.message, 'error');
      } else {
        showToast('Review posted successfully!', 'success');
        setComment('');
      }
    } catch (err) {
      console.error(err);
    } finally {
      setSubmittingReview(false);
    }
  };

  const handleIncrementPromoView = async (promoId: string, currentViews: number) => {
    try {
      await supabase
        .from('promotions')
        .update({ views: currentViews + 1 })
        .eq('id', promoId);
      
      setPromotions(prev => 
        prev.map(p => p.id === promoId ? { ...p, views: p.views + 1 } : p)
      );
    } catch (err) {
      console.error('Increment view error:', err);
    }
  };

  if (loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 text-center font-bold text-slate-500">
        Loading business profile...
      </div>
    );
  }

  if (!business) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 text-center font-bold text-slate-500">
        Business profile not found.
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-12">
      
      {/* Cover and header card */}
      <div className="bg-white rounded-3xl border border-slate-100 shadow-sm overflow-hidden">
        
        {/* Cover image header */}
        <div className="h-64 sm:h-80 bg-slate-900 relative">
          {business.cover_image_url ? (
            <img src={business.cover_image_url} alt="Cover image" className="w-full h-full object-cover opacity-80" />
          ) : (
            <div className="w-full h-full bg-gradient-to-r from-[#1A1A2E] to-[#1F4068] opacity-80 flex items-center justify-center text-white text-3xl font-extrabold" />
          )}
          
          <button
            onClick={handleBookmarkToggle}
            disabled={savingBookmark}
            className={`absolute top-6 right-6 p-3 rounded-full shadow-lg backdrop-blur-md transition-all font-semibold ${
              isSaved 
                ? 'bg-[#FF6B35] text-white' 
                : 'bg-white/90 text-slate-800 hover:bg-white hover:scale-105'
            }`}
          >
            {isSaved ? '★ Saved' : '☆ Bookmark'}
          </button>
        </div>

        {/* Profile info block */}
        <div className="p-8 relative flex flex-col md:flex-row gap-8 items-start">
          <div className="w-28 h-28 bg-white border border-slate-200 shadow-lg rounded-2xl flex items-center justify-center font-black text-[#1A1A2E] text-4xl -mt-20 relative z-10 overflow-hidden">
            {business.logo_url ? (
              <img src={business.logo_url} alt="Logo" className="w-full h-full object-cover" />
            ) : (
              business.name.substring(0, 2).toUpperCase()
            )}
          </div>

          <div className="flex-1 space-y-3">
            <div className="flex flex-wrap items-center gap-3">
              <h1 className="text-3xl font-extrabold text-[#1A1A2E]">{business.name}</h1>
              {business.is_verified && (
                <span className="px-2.5 py-0.5 bg-emerald-50 text-emerald-600 border border-emerald-200 rounded-md text-xs font-bold uppercase">
                  ✓ Verified Partner
                </span>
              )}
            </div>

            <div className="flex flex-wrap items-center gap-4 text-sm font-semibold text-slate-500">
              <span className="px-2.5 py-0.5 bg-slate-100 text-slate-600 rounded-md">{business.category}</span>
              <div className="flex items-center gap-1 text-amber-500">
                <span>★</span>
                <span className="text-slate-800 font-bold">{business.rating}</span>
                <span className="text-slate-400">({business.total_reviews} reviews)</span>
              </div>
              <span>📍 {business.city}</span>
            </div>

            <p className="text-slate-600 font-medium max-w-3xl leading-relaxed">{business.description}</p>
            
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3 text-xs font-bold text-slate-500 pt-4">
              <div>📞 Phone: <span className="text-slate-800">{business.phone || 'N/A'}</span></div>
              <div>✉️ Email: <span className="text-slate-800">{business.email || 'N/A'}</span></div>
              <div>🌐 Web: <a href={business.website || '#'} target="_blank" className="text-[#FF6B35] hover:underline">{business.website || 'N/A'}</a></div>
              <div className="sm:col-span-2 md:col-span-3">🗺️ Address: <span className="text-slate-800">{business.address || 'N/A'}</span></div>
            </div>
          </div>
        </div>

      </div>

      {/* Promotions & Deals grid */}
      <div className="space-y-6">
        <h2 className="text-2xl font-extrabold text-[#1A1A2E] flex items-center gap-2">
          <span>⚡</span> Active Deals & Campaigns
        </h2>

        {promotions.length === 0 ? (
          <div className="bg-white border border-slate-100 p-10 rounded-2xl text-center text-slate-500 font-semibold shadow-sm">
            {"This business doesn't have any active promotions at the moment."}
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
            {promotions.map((promo) => (
              <div key={promo.id} className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6 space-y-4 hover:shadow-md transition-shadow relative overflow-hidden">
                <div className="flex justify-between items-start gap-4">
                  <span className="px-3.5 py-1 bg-amber-50 text-[#FF6B35] border border-[#FF6B35]/10 rounded-lg text-sm font-bold uppercase">
                    {promo.discount_percent}% OFF
                  </span>
                  
                  <button
                    onClick={() => handleIncrementPromoView(promo.id, promo.views)}
                    className="text-xs text-slate-400 font-bold hover:text-slate-600 transition-colors flex items-center gap-1.5"
                  >
                    👁️ {promo.views} Views
                  </button>
                </div>

                <div>
                  <h3 className="font-extrabold text-xl text-slate-800">{promo.title}</h3>
                  <p className="text-sm text-slate-500 mt-1">{promo.description}</p>
                </div>

                <div className="bg-slate-50 border border-slate-100 p-4 rounded-xl flex justify-between items-center">
                  <div>
                    <p className="text-[10px] text-slate-400 font-bold uppercase tracking-wider">Promo Code</p>
                    <span className="font-mono text-sm font-extrabold text-slate-800">{promo.promo_code || 'No Code Needed'}</span>
                  </div>
                  <div className="text-right">
                    <p className="text-[10px] text-slate-400 font-bold uppercase tracking-wider">Valid Till</p>
                    <span className="text-xs font-bold text-slate-700">{promo.end_date || 'Ongoing'}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Reviews & Feedback Section */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        
        {/* Review list */}
        <div className="lg:col-span-2 space-y-6">
          <h2 className="text-2xl font-extrabold text-[#1A1A2E] flex items-center gap-2">
            <span>💬</span> Customer Reviews ({reviews.length})
          </h2>

          {reviews.length === 0 ? (
            <div className="bg-white border border-slate-100 p-10 rounded-2xl text-center text-slate-500 font-semibold shadow-sm">
              No reviews yet. Be the first to leave a comment!
            </div>
          ) : (
            <div className="space-y-4">
              {reviews.map((rev) => (
                <div key={rev.id} className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-4">
                  <div className="flex justify-between items-center">
                    <div className="flex items-center gap-3">
                      <div className="w-10 h-10 bg-slate-100 rounded-full flex items-center justify-center font-bold text-slate-600">
                        {rev.profiles?.full_name ? rev.profiles.full_name.substring(0, 2).toUpperCase() : 'U'}
                      </div>
                      <div>
                        <h4 className="font-bold text-slate-800 text-sm">{rev.profiles?.full_name || 'Anonymous'}</h4>
                        <p className="text-slate-400 text-[10px] font-semibold">{new Date(rev.created_at).toLocaleDateString()}</p>
                      </div>
                    </div>
                    
                    <div className="flex items-center gap-0.5 text-amber-500 font-bold text-sm">
                      <span>★</span>
                      <span>{rev.rating}</span>
                    </div>
                  </div>

                  <p className="text-slate-600 font-medium text-sm leading-relaxed">{rev.comment}</p>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Submit review card */}
        <div className="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm h-fit space-y-6">
          <h3 className="text-xl font-extrabold text-[#1A1A2E]">Write a Review</h3>

          {user ? (
            <form onSubmit={handleReviewSubmit} className="space-y-4">
              
              {/* Star selector */}
              <div>
                <label className="block text-xs font-bold text-slate-500 uppercase mb-2">Rating</label>
                <div className="flex gap-2">
                  {[1, 2, 3, 4, 5].map((star) => (
                    <button
                      key={star}
                      type="button"
                      onClick={() => setRating(star)}
                      className={`text-2xl transition-transform hover:scale-110 ${
                        star <= rating ? 'text-amber-500' : 'text-slate-200'
                      }`}
                    >
                      ★
                    </button>
                  ))}
                </div>
              </div>

              {/* Comment text */}
              <div>
                <label htmlFor="comment" className="block text-xs font-bold text-slate-500 uppercase mb-2">Comment</label>
                <textarea
                  id="comment"
                  rows={4}
                  value={comment}
                  onChange={(e) => setComment(e.target.value)}
                  placeholder="Share your experience with this business..."
                  required
                  className="w-full border border-slate-200 rounded-xl p-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
                />
              </div>

              <button
                type="submit"
                disabled={submittingReview}
                className="w-full bg-[#FF6B35] hover:bg-[#E8551E] text-white py-3 font-bold rounded-xl shadow-lg shadow-[#FF6B35]/15 transition-colors"
              >
                {submittingReview ? 'Posting...' : 'Post Review'}
              </button>

            </form>
          ) : (
            <div className="text-center p-6 space-y-4 bg-slate-50 rounded-2xl border border-slate-100">
              <p className="text-slate-500 font-semibold text-sm">{"Please login to write reviews."}</p>
              <Link href="/login" className="px-4 py-2 bg-[#1A1A2E] hover:bg-slate-800 text-white text-xs font-bold rounded-lg inline-block">
                Go to Login
              </Link>
            </div>
          )}

        </div>
      </div>

    </div>
  );
}
