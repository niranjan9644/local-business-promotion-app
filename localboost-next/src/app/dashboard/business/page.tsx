'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { supabase } from '@/lib/supabase';
import { useToast } from '@/components/Providers';

export default function BusinessFormPage() {
  const router = useRouter();
  const { user, role, loading: authLoading } = useAuth();
  const { showToast } = useToast();

  const [hasBusiness, setHasBusiness] = useState(false);
  const [businessId, setBusinessId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  // Form Fields
  const [formData, setFormData] = useState({
    name: '',
    category: 'Food',
    description: '',
    address: '',
    city: 'Bangalore',
    phone: '',
    email: '',
    website: '',
  });
  const [submitting, setSubmitting] = useState(false);

  const fetchExistingBusiness = async (userId: string) => {
    setLoading(true);
    try {
      const { data, error } = await supabase
        .from('businesses')
        .select('*')
        .eq('owner_id', userId)
        .maybeSingle();

      if (error) {
        console.error(error.message);
      } else if (data) {
        setHasBusiness(true);
        setBusinessId(data.id);
        setFormData({
          name: data.name || '',
          category: data.category || 'Food',
          description: data.description || '',
          address: data.address || '',
          city: data.city || 'Bangalore',
          phone: data.phone || '',
          email: data.email || '',
          website: data.website || '',
        });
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

    fetchExistingBusiness(user.id);
  }, [user, role, authLoading]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;

    setSubmitting(true);
    try {
      if (hasBusiness && businessId) {
        // UPDATE
        const { error } = await supabase
          .from('businesses')
          .update({
            name: formData.name,
            category: formData.category,
            description: formData.description,
            address: formData.address,
            city: formData.city,
            phone: formData.phone,
            email: formData.email,
            website: formData.website,
          })
          .eq('id', businessId);

        if (error) {
          showToast(error.message, 'error');
        } else {
          showToast('Business profile updated successfully!', 'success');
          router.push('/dashboard');
        }
      } else {
        // INSERT
        const { error } = await supabase
          .from('businesses')
          .insert({
            owner_id: user.id,
            name: formData.name,
            category: formData.category,
            description: formData.description,
            address: formData.address,
            city: formData.city,
            phone: formData.phone,
            email: formData.email,
            website: formData.website,
            is_active: true,
            is_verified: false,
          });

        if (error) {
          showToast(error.message, 'error');
        } else {
          showToast('Business profile created successfully! Admin verification pending.', 'success');
          router.push('/dashboard');
        }
      }
    } catch (err: any) {
      showToast(err.message || 'Operation failed', 'error');
    } finally {
      setSubmitting(false);
    }
  };

  if (authLoading || loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 text-center font-bold text-slate-500">
        Loading profile manager...
      </div>
    );
  }

  return (
    <div className="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      
      <div>
        <h1 className="text-3xl font-extrabold text-[#1A1A2E]">
          {hasBusiness ? 'Edit Business Profile' : 'List New Business'}
        </h1>
        <p className="text-slate-500 font-medium">
          {hasBusiness 
            ? 'Adjust details, contact fields, and address markers.' 
            : 'Fill in your store particulars to register in the community database.'}
        </p>
      </div>

      <form onSubmit={handleSubmit} className="bg-white p-8 rounded-3xl border border-slate-100 shadow-xl space-y-6">
        
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label htmlFor="b-name" className="block text-xs font-bold text-slate-500 uppercase mb-2">Store Name</label>
            <input
              id="b-name"
              type="text"
              required
              value={formData.name}
              onChange={(e) => setFormData({ ...formData, name: e.target.value })}
              placeholder="e.g. Petal Bakery House"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>
          <div>
            <label htmlFor="b-cat" className="block text-xs font-bold text-slate-500 uppercase mb-2">Category</label>
            <select
              id="b-cat"
              value={formData.category}
              onChange={(e) => setFormData({ ...formData, category: e.target.value })}
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            >
              <option value="Food">Food & Drink</option>
              <option value="Salon">Salon & Beauty</option>
              <option value="Retail">Retail Shops</option>
              <option value="Services">Services</option>
            </select>
          </div>
        </div>

        <div>
          <label htmlFor="b-desc" className="block text-xs font-bold text-slate-500 uppercase mb-2">Store Description</label>
          <textarea
            id="b-desc"
            rows={4}
            required
            value={formData.description}
            onChange={(e) => setFormData({ ...formData, description: e.target.value })}
            placeholder="Introduce your business offerings, specialities, history, and active inventory styles..."
            className="w-full border border-slate-200 rounded-xl p-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div className="sm:col-span-2">
            <label htmlFor="b-addr" className="block text-xs font-bold text-slate-500 uppercase mb-2">Store Address</label>
            <input
              id="b-addr"
              type="text"
              required
              value={formData.address}
              onChange={(e) => setFormData({ ...formData, address: e.target.value })}
              placeholder="e.g. 12th Main Road, Indiranagar"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>
          <div>
            <label htmlFor="b-city" className="block text-xs font-bold text-slate-500 uppercase mb-2">City</label>
            <select
              id="b-city"
              value={formData.city}
              onChange={(e) => setFormData({ ...formData, city: e.target.value })}
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            >
              <option value="Delhi">Delhi</option>
              <option value="Mumbai">Mumbai</option>
              <option value="Bangalore">Bangalore</option>
              <option value="Pune">Pune</option>
            </select>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div>
            <label htmlFor="b-phone" className="block text-xs font-bold text-slate-500 uppercase mb-2">Phone</label>
            <input
              id="b-phone"
              type="text"
              value={formData.phone}
              onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
              placeholder="e.g. +91 9876543210"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>
          <div>
            <label htmlFor="b-email" className="block text-xs font-bold text-slate-500 uppercase mb-2">Support Email</label>
            <input
              id="b-email"
              type="email"
              value={formData.email}
              onChange={(e) => setFormData({ ...formData, email: e.target.value })}
              placeholder="e.g. info@petalbakery.com"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>
          <div>
            <label htmlFor="b-web" className="block text-xs font-bold text-slate-500 uppercase mb-2">Website URL</label>
            <input
              id="b-web"
              type="url"
              value={formData.website}
              onChange={(e) => setFormData({ ...formData, website: e.target.value })}
              placeholder="e.g. https://petalbakery.com"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>
        </div>

        <div className="flex gap-4 pt-4">
          <button
            type="button"
            onClick={() => router.back()}
            className="flex-1 py-3.5 border border-slate-200 hover:bg-slate-50 text-slate-700 font-bold rounded-xl text-center"
          >
            Cancel
          </button>
          
          <button
            type="submit"
            disabled={submitting}
            className="flex-1 bg-[#FF6B35] hover:bg-[#E8551E] text-white py-3.5 font-bold rounded-xl shadow-lg shadow-[#FF6B35]/20 transition-all hover:-translate-y-0.5"
          >
            {submitting ? 'Saving...' : (hasBusiness ? 'Update Profile' : 'Register Store')}
          </button>
        </div>

      </form>

    </div>
  );
}
