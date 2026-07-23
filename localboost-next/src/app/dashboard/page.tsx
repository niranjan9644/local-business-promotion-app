'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { supabase } from '@/lib/supabase';
import { Business, Promotion } from '@/types/database.types';
import { useToast } from '@/components/Providers';

export default function DashboardPage() {
  const router = useRouter();
  const { user, role, loading: authLoading } = useAuth();
  const { showToast } = useToast();

  const [business, setBusiness] = useState<Business | null>(null);
  const [promotions, setPromotions] = useState<Promotion[]>([]);
  const [loading, setLoading] = useState(true);

  // Add Promotion form state
  const [showAddForm, setShowAddForm] = useState(false);
  const [newPromo, setNewPromo] = useState({
    title: '',
    description: '',
    discount_percent: 15,
    promo_code: '',
    end_date: '',
  });
  const [submittingPromo, setSubmittingPromo] = useState(false);

  // File upload state
  const [uploadingLogo, setUploadingLogo] = useState(false);
  const [uploadingCover, setUploadingCover] = useState(false);

  const fetchDashboardData = async (userId: string) => {
    setLoading(true);
    try {
      // 1. Fetch business owned by user
      const { data: bizData, error: bizError } = await supabase
        .from('businesses')
        .select('*')
        .eq('owner_id', userId)
        .maybeSingle();

      if (bizError) {
        console.error(bizError.message);
      } else if (bizData) {
        setBusiness(bizData as Business);

        // 2. Fetch promotions for this business
        const { data: promoData } = await supabase
          .from('promotions')
          .select('*')
          .eq('business_id', bizData.id)
          .order('created_at', { ascending: false });

        if (promoData) setPromotions(promoData as Promotion[]);
      }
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
    if (role && role !== 'business_owner' && role !== 'admin') {
      router.push('/');
      return;
    }

    fetchDashboardData(user.id);
  }, [user, role, authLoading]);

  // CRUD: Toggle active status
  const handleTogglePromoActive = async (promo: Promotion) => {
    try {
      const { error } = await supabase
        .from('promotions')
        .update({ is_active: !promo.is_active })
        .eq('id', promo.id);

      if (error) {
        showToast(error.message, 'error');
      } else {
        setPromotions(prev =>
          prev.map(p => (p.id === promo.id ? { ...p, is_active: !p.is_active } : p))
        );
        showToast(`Promotion status updated!`, 'success');
      }
    } catch (err) {
      console.error(err);
    }
  };

  // CRUD: Delete promotion
  const handleDeletePromo = async (promoId: string) => {
    if (!confirm('Are you sure you want to delete this promotion?')) return;
    try {
      const { error } = await supabase
        .from('promotions')
        .delete()
        .eq('id', promoId);

      if (error) {
        showToast(error.message, 'error');
      } else {
        setPromotions(prev => prev.filter(p => p.id !== promoId));
        showToast('Promotion deleted', 'info');
      }
    } catch (err) {
      console.error(err);
    }
  };

  // CRUD: Add promotion
  const handleAddPromoSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!business) return;

    setSubmittingPromo(true);
    try {
      const { data, error } = await supabase
        .from('promotions')
        .insert({
          business_id: business.id,
          title: newPromo.title,
          description: newPromo.description,
          discount_percent: newPromo.discount_percent,
          promo_code: newPromo.promo_code || null,
          end_date: newPromo.end_date || null,
          is_active: true,
        })
        .select()
        .single();

      if (error) {
        showToast(error.message, 'error');
      } else if (data) {
        setPromotions(prev => [data as Promotion, ...prev]);
        showToast('New promotion launched!', 'success');
        setShowAddForm(false);
        setNewPromo({
          title: '',
          description: '',
          discount_percent: 15,
          promo_code: '',
          end_date: '',
        });
      }
    } catch (err) {
      console.error(err);
    } finally {
      setSubmittingPromo(false);
    }
  };

  // Storage: Upload Images
  const handleImageUpload = async (event: React.ChangeEvent<HTMLInputElement>, type: 'logo' | 'cover') => {
    const file = event.target.files?.[0];
    if (!file || !business) return;

    const isLogo = type === 'logo';
    if (isLogo) setUploadingLogo(true);
    else setUploadingCover(true);

    try {
      const fileExt = file.name.split('.').pop();
      const fileName = `${business.id}-${Date.now()}.${fileExt}`;
      const filePath = `${isLogo ? 'logos' : 'covers'}/${fileName}`;

      // Upload file to Supabase Storage Bucket
      const { error: uploadError } = await supabase.storage
        .from('business-images')
        .upload(filePath, file, { cacheControl: '3600', upsert: true });

      if (uploadError) {
        // Fallback: If bucket does not exist, tell owner to create bucket first
        showToast(`Upload failed. Ensure Supabase Storage bucket 'business-images' is created.`, 'error');
        console.error(uploadError);
      } else {
        // Get public URL
        const { data } = supabase.storage
          .from('business-images')
          .getPublicUrl(filePath);

        if (data?.publicUrl) {
          const updateField = isLogo ? 'logo_url' : 'cover_image_url';
          
          const { error: updateError } = await supabase
            .from('businesses')
            .update({ [updateField]: data.publicUrl })
            .eq('id', business.id);

          if (updateError) {
            showToast(updateError.message, 'error');
          } else {
            setBusiness(prev => prev ? { ...prev, [updateField]: data.publicUrl } : null);
            showToast(`${isLogo ? 'Logo' : 'Cover image'} updated successfully!`, 'success');
          }
        }
      }
    } catch (err: any) {
      showToast(err.message || 'Upload failed', 'error');
    } finally {
      if (isLogo) setUploadingLogo(false);
      else setUploadingCover(false);
    }
  };

  if (authLoading || loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 text-center font-bold text-slate-500">
        Loading dashboard...
      </div>
    );
  }

  // If no business registered
  if (!business) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-20 text-center space-y-6">
        <div className="text-6xl">🏪</div>
        <h1 className="text-3xl font-extrabold text-[#1A1A2E]">Register Your Business</h1>
        <p className="text-slate-500 font-medium max-w-md mx-auto">
          {"You haven't listed a business profile under this account yet. Setup your profile now to start launching promotional campaigns."}
        </p>
        <Link
          href="/dashboard/business"
          className="px-6 py-3.5 bg-[#FF6B35] hover:bg-[#E8551E] text-white font-bold rounded-xl shadow-lg inline-block"
        >
          Create Business Profile &rarr;
        </Link>
      </div>
    );
  }

  const totalPromoViews = promotions.reduce((acc, curr) => acc + (curr.views || 0), 0);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-10">
      
      {/* Top Welcome Title */}
      <div className="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-[#1A1A2E]">Owner Console</h1>
          <p className="text-slate-500 font-medium">Manage promotions, views, and store details for {business.name}.</p>
        </div>
        <Link
          href={`/business/${business.id}`}
          className="px-5 py-2.5 bg-slate-900 hover:bg-slate-800 text-white font-bold rounded-xl text-sm w-fit"
        >
          View Public Page &rarr;
        </Link>
      </div>

      {/* Aggregate Stats Section */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-6">
        <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-1">
          <span className="text-slate-400 text-xs font-bold uppercase tracking-wider">Promotion Views</span>
          <div className="text-3xl font-extrabold text-[#1A1A2E]">{totalPromoViews}</div>
        </div>
        <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-1">
          <span className="text-slate-400 text-xs font-bold uppercase tracking-wider">Store Rating</span>
          <div className="text-3xl font-extrabold text-amber-500 flex items-center gap-1">
            <span>★</span> {business.rating}
          </div>
        </div>
        <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-1">
          <span className="text-slate-400 text-xs font-bold uppercase tracking-wider">Total Reviews</span>
          <div className="text-3xl font-extrabold text-[#1A1A2E]">{business.total_reviews}</div>
        </div>
      </div>

      {/* Business Details & Assets Upload */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        
        {/* Profile Card */}
        <div className="lg:col-span-2 bg-white p-6 rounded-3xl border border-slate-100 shadow-sm space-y-6">
          <div className="flex justify-between items-center">
            <h2 className="text-xl font-extrabold text-[#1A1A2E]">Business Profile</h2>
            <Link href="/dashboard/business" className="text-xs font-bold text-[#FF6B35] hover:underline">Edit Profile Info</Link>
          </div>

          <div className="space-y-4">
            <div className="flex flex-col sm:flex-row gap-6 items-center sm:items-start border-b border-slate-50 pb-6">
              
              <div className="w-20 h-20 bg-slate-50 border border-slate-200 rounded-xl flex items-center justify-center font-bold text-slate-400 overflow-hidden relative">
                {business.logo_url ? (
                  <img src={business.logo_url} alt="Logo" className="w-full h-full object-cover" />
                ) : (
                  'LOGO'
                )}
                {uploadingLogo && <div className="absolute inset-0 bg-white/80 flex items-center justify-center text-xs font-bold">...</div>}
              </div>

              <div className="flex-1 space-y-2 text-center sm:text-left">
                <h3 className="font-extrabold text-lg text-slate-800">{business.name}</h3>
                <p className="text-sm text-slate-500 line-clamp-2">{business.description}</p>
                <div className="text-xs text-slate-400 font-bold">📍 {business.address}, {business.city}</div>
              </div>

            </div>

            {/* Logo/Cover upload actions */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-bold text-slate-500 uppercase mb-2">Upload Store Logo</label>
                <input
                  type="file"
                  accept="image/*"
                  onChange={(e) => handleImageUpload(e, 'logo')}
                  disabled={uploadingLogo}
                  className="w-full text-xs text-slate-500 file:mr-4 file:py-2 file:px-4 file:rounded-xl file:border-0 file:text-xs file:font-semibold file:bg-[#FF6B35]/10 file:text-[#FF6B35] hover:file:bg-[#FF6B35]/15 cursor-pointer"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-500 uppercase mb-2">Upload Cover Image</label>
                <input
                  type="file"
                  accept="image/*"
                  onChange={(e) => handleImageUpload(e, 'cover')}
                  disabled={uploadingCover}
                  className="w-full text-xs text-slate-500 file:mr-4 file:py-2 file:px-4 file:rounded-xl file:border-0 file:text-xs file:font-semibold file:bg-slate-900/10 file:text-slate-800 hover:file:bg-slate-900/15 cursor-pointer"
                />
              </div>
            </div>

          </div>
        </div>

        {/* Action center / Quick links */}
        <div className="bg-slate-900 text-white p-6 rounded-3xl space-y-4 flex flex-col justify-between">
          <div className="space-y-2">
            <h3 className="font-bold text-lg">Quick Guide</h3>
            <p className="text-xs text-slate-400 leading-relaxed">
              Launch promotions to display coupon offers in the feed. When nearby users search or open the home page, your brand and active deals will show up live. Upload images to maintain a verified store ranking!
            </p>
          </div>
          
          <button
            onClick={() => setShowAddForm(!showAddForm)}
            className="w-full py-3 bg-[#FF6B35] hover:bg-[#E8551E] text-white font-bold rounded-xl text-sm transition-colors mt-6"
          >
            {showAddForm ? 'Cancel Form' : '📢 Create New Promotion'}
          </button>
        </div>

      </div>

      {/* Promotion Add Form (Conditional) */}
      {showAddForm && (
        <form onSubmit={handleAddPromoSubmit} className="bg-white p-8 rounded-3xl border border-[#FF6B35]/25 shadow-xl max-w-xl mx-auto space-y-4 animate-fadeIn">
          <h3 className="text-xl font-extrabold text-[#1A1A2E]">New Promo Offer</h3>
          
          <div>
            <label htmlFor="p-title" className="block text-xs font-bold text-slate-500 uppercase mb-2">Offer Title</label>
            <input
              id="p-title"
              type="text"
              required
              value={newPromo.title}
              onChange={(e) => setNewPromo({ ...newPromo, title: e.target.value })}
              placeholder="e.g. Free Garlic Bread on orders > ₹500"
              className="w-full border border-slate-200 rounded-xl px-4 py-2.5 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>

          <div>
            <label htmlFor="p-desc" className="block text-xs font-bold text-slate-500 uppercase mb-2">Description</label>
            <textarea
              id="p-desc"
              rows={2}
              required
              value={newPromo.description}
              onChange={(e) => setNewPromo({ ...newPromo, description: e.target.value })}
              placeholder="Provide offer details, constraints, and valid items..."
              className="w-full border border-slate-200 rounded-xl p-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label htmlFor="p-discount" className="block text-xs font-bold text-slate-500 uppercase mb-2">Discount %</label>
              <input
                id="p-discount"
                type="number"
                min={0}
                max={100}
                required
                value={newPromo.discount_percent}
                onChange={(e) => setNewPromo({ ...newPromo, discount_percent: parseInt(e.target.value) || 0 })}
                className="w-full border border-slate-200 rounded-xl px-4 py-2.5 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
              />
            </div>
            <div>
              <label htmlFor="p-code" className="block text-xs font-bold text-slate-500 uppercase mb-2">Promo Code</label>
              <input
                id="p-code"
                type="text"
                value={newPromo.promo_code}
                onChange={(e) => setNewPromo({ ...newPromo, promo_code: e.target.value })}
                placeholder="e.g. BOGOFREE"
                className="w-full border border-slate-200 rounded-xl px-4 py-2.5 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
              />
            </div>
          </div>

          <div>
            <label htmlFor="p-end" className="block text-xs font-bold text-slate-500 uppercase mb-2">End Date</label>
            <input
              id="p-end"
              type="date"
              value={newPromo.end_date}
              onChange={(e) => setNewPromo({ ...newPromo, end_date: e.target.value })}
              className="w-full border border-slate-200 rounded-xl px-4 py-2.5 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>

          <button
            type="submit"
            disabled={submittingPromo}
            className="w-full bg-[#FF6B35] hover:bg-[#E8551E] text-white py-3 font-bold rounded-xl shadow-lg transition-colors"
          >
            {submittingPromo ? 'Launching...' : 'Launch Promotion 🚀'}
          </button>
        </form>
      )}

      {/* Promotions List (CRUD Table) */}
      <div className="space-y-4">
        <h2 className="text-2xl font-extrabold text-[#1A1A2E]">Active Campaigns</h2>

        {promotions.length === 0 ? (
          <div className="bg-white border border-slate-100 p-10 rounded-2xl text-center text-slate-500 font-semibold shadow-sm">
            {"You haven't added any promotions yet. Click 'Create New Promotion' above to begin."}
          </div>
        ) : (
          <div className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-100 bg-slate-50 text-xs font-bold text-slate-400 uppercase">
                  <th className="p-4 sm:p-5">Title</th>
                  <th className="p-4 sm:p-5">Discount</th>
                  <th className="p-4 sm:p-5">Code</th>
                  <th className="p-4 sm:p-5">Views</th>
                  <th className="p-4 sm:p-5">Status</th>
                  <th className="p-4 sm:p-5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50 text-sm font-semibold text-slate-700">
                {promotions.map((promo) => (
                  <tr key={promo.id} className="hover:bg-slate-50/50">
                    <td className="p-4 sm:p-5">
                      <div>
                        <div className="font-bold text-slate-800">{promo.title}</div>
                        <div className="text-xs text-slate-400 line-clamp-1">{promo.description}</div>
                      </div>
                    </td>
                    <td className="p-4 sm:p-5 text-[#FF6B35]">{promo.discount_percent}%</td>
                    <td className="p-4 sm:p-5 font-mono text-xs">{promo.promo_code || 'N/A'}</td>
                    <td className="p-4 sm:p-5">{promo.views || 0}</td>
                    <td className="p-4 sm:p-5">
                      <button
                        onClick={() => handleTogglePromoActive(promo)}
                        className={`px-2.5 py-1 rounded-md text-xs font-bold uppercase border transition-colors ${
                          promo.is_active
                            ? 'bg-emerald-50 text-emerald-600 border-emerald-200 hover:bg-emerald-100'
                            : 'bg-slate-50 text-slate-400 border-slate-200 hover:bg-slate-100'
                        }`}
                      >
                        {promo.is_active ? 'Active' : 'Inactive'}
                      </button>
                    </td>
                    <td className="p-4 sm:p-5 text-right">
                      <button
                        onClick={() => handleDeletePromo(promo.id)}
                        className="text-rose-600 hover:text-rose-800 font-bold"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

    </div>
  );
}
