'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { supabase } from '@/lib/supabase';
import { Business } from '@/types/database.types';
import { useToast } from '@/components/Providers';

export default function AdminPage() {
  const router = useRouter();
  const { user, role, loading: authLoading } = useAuth();
  const { showToast } = useToast();

  const [businesses, setBusinesses] = useState<Business[]>([]);
  const [loading, setLoading] = useState(true);

  const fetchAllBusinesses = async () => {
    setLoading(true);
    try {
      const { data, error } = await supabase
        .from('businesses')
        .select('*')
        .order('created_at', { ascending: false });

      if (error) {
        console.error(error.message);
      } else if (data) {
        setBusinesses(data as Business[]);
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
    if (role !== 'admin' && role !== 'business_owner') {
      // Allow business owners to view dashboard stubs, but restrict admin actions
      showToast('Admin access required', 'error');
      router.push('/');
      return;
    }

    fetchAllBusinesses();
  }, [user, role, authLoading]);

  const handleToggleVerify = async (biz: Business) => {
    try {
      const { error } = await supabase
        .from('businesses')
        .update({ is_verified: !biz.is_verified })
        .eq('id', biz.id);

      if (error) {
        showToast(error.message, 'error');
      } else {
        setBusinesses(prev =>
          prev.map(b => (b.id === biz.id ? { ...b, is_verified: !b.is_verified } : b))
        );
        showToast(`Verification status updated for ${biz.name}`, 'success');
      }
    } catch (err) {
      console.error(err);
    }
  };

  const handleToggleActive = async (biz: Business) => {
    try {
      const { error } = await supabase
        .from('businesses')
        .update({ is_active: !biz.is_active })
        .eq('id', biz.id);

      if (error) {
        showToast(error.message, 'error');
      } else {
        setBusinesses(prev =>
          prev.map(b => (b.id === biz.id ? { ...b, is_active: !b.is_active } : b))
        );
        showToast(`Active status updated for ${biz.name}`, 'success');
      }
    } catch (err) {
      console.error(err);
    }
  };

  if (authLoading || loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 text-center font-bold text-slate-500">
        Loading admin console...
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      
      <div>
        <h1 className="text-3xl font-extrabold text-slate-900">Admin Control Panel</h1>
        <p className="text-slate-500 font-medium">Manage verification status and activate/deactivate listings.</p>
      </div>

      <div className="bg-white rounded-3xl border border-slate-100 shadow-sm overflow-x-auto">
        <table className="w-full text-left border-collapse">
          <thead>
            <tr className="border-b border-slate-100 bg-slate-50 text-xs font-bold text-slate-400 uppercase">
              <th className="p-4 sm:p-5">Business Details</th>
              <th className="p-4 sm:p-5">Location</th>
              <th className="p-4 sm:p-5">Category</th>
              <th className="p-4 sm:p-5">Verification</th>
              <th className="p-4 sm:p-5">Status</th>
              <th className="p-4 sm:p-5 text-right">Overrides</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-50 text-sm font-semibold text-slate-700">
            {businesses.length === 0 ? (
              <tr>
                <td colSpan={6} className="p-10 text-center text-slate-400 font-medium">
                  No businesses found in directory.
                </td>
              </tr>
            ) : (
              businesses.map((biz) => (
                <tr key={biz.id} className="hover:bg-slate-50/50">
                  <td className="p-4 sm:p-5">
                    <div>
                      <div className="font-extrabold text-slate-800">{biz.name}</div>
                      <div className="text-xs text-slate-400">{biz.email || 'No email'}</div>
                    </div>
                  </td>
                  <td className="p-4 sm:p-5 text-xs text-slate-500 font-bold">📍 {biz.city}</td>
                  <td className="p-4 sm:p-5">
                    <span className="px-2.5 py-1 bg-slate-100 text-slate-600 rounded-lg text-xs font-bold">
                      {biz.category}
                    </span>
                  </td>
                  <td className="p-4 sm:p-5">
                    <span className={`px-2.5 py-1 rounded-full text-xs font-bold ${
                      biz.is_verified ? 'bg-emerald-50 text-emerald-600' : 'bg-amber-50 text-amber-600'
                    }`}>
                      {biz.is_verified ? '✓ Verified' : 'Pending'}
                    </span>
                  </td>
                  <td className="p-4 sm:p-5">
                    <span className={`px-2.5 py-1 rounded-full text-xs font-bold ${
                      biz.is_active ? 'bg-indigo-50 text-indigo-600' : 'bg-rose-50 text-rose-600'
                    }`}>
                      {biz.is_active ? 'Active' : 'Disabled'}
                    </span>
                  </td>
                  <td className="p-4 sm:p-5 text-right space-x-3">
                    <button
                      onClick={() => handleToggleVerify(biz)}
                      className="text-xs font-bold text-amber-600 hover:underline"
                    >
                      {biz.is_verified ? 'Unverify' : 'Verify'}
                    </button>
                    <button
                      onClick={() => handleToggleActive(biz)}
                      className={`text-xs font-bold hover:underline ${
                        biz.is_active ? 'text-rose-600' : 'text-emerald-600'
                      }`}
                    >
                      {biz.is_active ? 'Deactivate' : 'Activate'}
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

    </div>
  );
}
