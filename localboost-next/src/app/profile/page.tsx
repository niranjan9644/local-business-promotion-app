'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { supabase } from '@/lib/supabase';
import { Business, Review } from '@/types/database.types';
import { useToast } from '@/components/Providers';
import Link from 'next/link';

interface SavedBusinessResponse {
  id: string;
  created_at: string;
  businesses: Business | null;
}

interface MyReviewResponse extends Review {
  businesses: {
    name: string;
  } | null;
}

export default function ProfilePage() {
  const router = useRouter();
  const { user, profile, refreshProfile, loading: authLoading } = useAuth();
  const { showToast } = useToast();

  const [savedList, setSavedList] = useState<SavedBusinessResponse[]>([]);
  const [myReviews, setMyReviews] = useState<MyReviewResponse[]>([]);
  const [loading, setLoading] = useState(true);

  // Edit details state
  const [isEditing, setIsEditing] = useState(false);
  const [fullName, setFullName] = useState('');
  const [city, setCity] = useState('');
  const [saving, setSaving] = useState(false);

  const fetchProfileData = async (userId: string) => {
    setLoading(true);
    try {
      // 1. Fetch saved businesses
      const { data: savedData } = await supabase
        .from('saved_businesses')
        .select('*, businesses(*)')
        .eq('user_id', userId);

      if (savedData) setSavedList(savedData as any[]);

      // 2. Fetch my reviews
      const { data: reviewData } = await supabase
        .from('reviews')
        .select('*, businesses(name)')
        .eq('user_id', userId)
        .order('created_at', { ascending: false });

      if (reviewData) setMyReviews(reviewData as any[]);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/login');
      return;
    }

    setFullName(profile?.full_name || '');
    setCity(profile?.city || '');
    fetchProfileData(user.id);
  }, [user, profile, authLoading]);

  const handleProfileUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;

    setSaving(true);
    try {
      const { error } = await supabase
        .from('profiles')
        .update({
          full_name: fullName,
          city: city,
        })
        .eq('id', user.id);

      if (error) {
        showToast(error.message, 'error');
      } else {
        await refreshProfile();
        showToast('Profile updated!', 'success');
        setIsEditing(false);
      }
    } catch (err: any) {
      showToast(err.message || 'Failed to save profile', 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleRemoveBookmark = async (savedId: string) => {
    try {
      const { error } = await supabase
        .from('saved_businesses')
        .delete()
        .eq('id', savedId);

      if (error) {
        showToast(error.message, 'error');
      } else {
        setSavedList(prev => prev.filter(item => item.id !== savedId));
        showToast('Bookmark removed', 'info');
      }
    } catch (err) {
      console.error(err);
    }
  };

  if (authLoading || loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 text-center font-bold text-slate-500">
        Loading profile...
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-12">
      
      {/* Profile summary header */}
      <div className="bg-white rounded-3xl border border-slate-100 p-8 shadow-sm flex flex-col md:flex-row justify-between items-start md:items-center gap-6">
        
        <div className="flex items-center gap-5">
          <div className="w-20 h-20 bg-[#FF6B35]/10 border border-[#FF6B35]/15 rounded-full flex items-center justify-center font-bold text-[#FF6B35] text-3xl">
            {profile?.full_name ? profile.full_name.substring(0,2).toUpperCase() : 'U'}
          </div>
          <div className="space-y-1">
            <h1 className="text-3xl font-extrabold text-[#1A1A2E]">{profile?.full_name || user?.email}</h1>
            <div className="flex items-center gap-2 text-xs font-bold text-slate-400">
              <span className="px-2 py-0.5 bg-slate-100 text-slate-600 rounded-md capitalize">{profile?.role}</span>
              <span>📍 {profile?.city || 'Local'}</span>
            </div>
          </div>
        </div>

        <button
          onClick={() => setIsEditing(!isEditing)}
          className="px-5 py-2.5 border border-slate-200 hover:bg-slate-50 font-bold rounded-xl text-sm"
        >
          {isEditing ? 'Cancel Edit' : '✍ Edit Details'}
        </button>

      </div>

      {/* Edit Profile Form Panel */}
      {isEditing && (
        <form onSubmit={handleProfileUpdate} className="bg-white p-6 rounded-3xl border border-[#FF6B35]/25 max-w-xl shadow-lg space-y-4 animate-fadeIn">
          <h3 className="text-lg font-extrabold text-[#1A1A2E]">Edit Details</h3>
          
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label htmlFor="p-name" className="block text-xs font-bold text-slate-500 uppercase mb-2">Display Name</label>
              <input
                id="p-name"
                type="text"
                required
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                className="w-full border border-slate-200 rounded-xl px-4 py-2.5 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
              />
            </div>
            <div>
              <label htmlFor="p-city" className="block text-xs font-bold text-slate-500 uppercase mb-2">Location/City</label>
              <input
                id="p-city"
                type="text"
                required
                value={city}
                onChange={(e) => setCity(e.target.value)}
                className="w-full border border-slate-200 rounded-xl px-4 py-2.5 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={saving}
            className="w-full bg-[#FF6B35] hover:bg-[#E8551E] text-white py-3 font-bold rounded-xl shadow-lg transition-colors"
          >
            {saving ? 'Saving...' : 'Save Changes'}
          </button>
        </form>
      )}

      {/* Split lists: Bookmarks & My Reviews */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-10">
        
        {/* Bookmarked lists */}
        <div className="space-y-6">
          <h2 className="text-2xl font-extrabold text-[#1A1A2E]">Bookmarks & Saved Stores</h2>

          {savedList.length === 0 ? (
            <div className="bg-white border border-slate-100 p-10 rounded-2xl text-center text-slate-500 font-semibold shadow-sm">
              {"You haven't bookmarked any businesses yet."}
            </div>
          ) : (
            <div className="space-y-4">
              {savedList.map((item) => {
                if (!item.businesses) return null;
                const biz = item.businesses;
                return (
                  <div key={item.id} className="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm flex items-center justify-between gap-4">
                    <div className="flex items-center gap-4">
                      <div className="w-12 h-12 bg-slate-50 rounded-xl shadow-inner border border-slate-100 flex items-center justify-center font-bold text-slate-400 overflow-hidden">
                        {biz.logo_url ? (
                          <img src={biz.logo_url} alt="Logo" className="w-full h-full object-cover" />
                        ) : (
                          biz.name.substring(0, 2).toUpperCase()
                        )}
                      </div>
                      <div>
                        <Link href={`/business/${biz.id}`} className="font-extrabold text-slate-800 hover:text-[#FF6B35] transition-colors">
                          {biz.name}
                        </Link>
                        <div className="text-xs font-semibold text-slate-400 mt-0.5">📍 {biz.city} • ★ {biz.rating}</div>
                      </div>
                    </div>

                    <button
                      onClick={() => handleRemoveBookmark(item.id)}
                      className="text-xs font-bold text-rose-600 hover:underline"
                    >
                      Remove
                    </button>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* My reviews list */}
        <div className="space-y-6">
          <h2 className="text-2xl font-extrabold text-[#1A1A2E]">My Submitted Reviews</h2>

          {myReviews.length === 0 ? (
            <div className="bg-white border border-slate-100 p-10 rounded-2xl text-center text-slate-500 font-semibold shadow-sm">
              {"You haven't submitted any reviews yet."}
            </div>
          ) : (
            <div className="space-y-4">
              {myReviews.map((rev) => (
                <div key={rev.id} className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-3">
                  <div className="flex justify-between items-center">
                    <div>
                      <h4 className="font-extrabold text-slate-800 text-sm">{rev.businesses?.name || 'Unknown Business'}</h4>
                      <span className="text-[10px] text-slate-400 font-semibold">{new Date(rev.created_at).toLocaleDateString()}</span>
                    </div>
                    
                    <div className="flex items-center gap-0.5 text-amber-500 font-bold text-sm">
                      <span>★</span>
                      <span>{rev.rating}</span>
                    </div>
                  </div>

                  <p className="text-slate-600 font-medium text-xs leading-relaxed">{rev.comment}</p>
                </div>
              ))}
            </div>
          )}
        </div>

      </div>

    </div>
  );
}
