'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { supabase } from '@/lib/supabase';
import { useToast } from '@/components/Providers';

export default function SignupPage() {
  const router = useRouter();
  const { showToast } = useToast();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [fullName, setFullName] = useState('');
  const [city, setCity] = useState('');
  const [role, setRole] = useState<'customer' | 'business_owner'>('customer');
  const [loading, setLoading] = useState(false);

  const handleSignup = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      const { data, error } = await supabase.auth.signUp({
        email,
        password,
        options: {
          data: {
            full_name: fullName,
            role,
            city,
          },
        },
      });

      if (error) {
        showToast(error.message, 'error');
      } else if (data?.user) {
        showToast('Account created successfully! Check your email or try logging in.', 'success');
        router.push('/login');
      }
    } catch (err: any) {
      showToast(err.message || 'Signup failed', 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 px-4 sm:px-6 lg:px-8 py-20">
      <div className="max-w-md w-full bg-white p-8 rounded-3xl border border-slate-100 shadow-xl space-y-6">
        
        <div className="text-center space-y-2">
          <h2 className="text-3xl font-extrabold text-[#1A1A2E]">Join LocalBoost</h2>
          <p className="text-slate-500 font-medium text-sm">Create an account to browse deals or list your storefront.</p>
        </div>

        <form onSubmit={handleSignup} className="space-y-4">
          <div>
            <label htmlFor="fullName" className="block text-xs font-bold text-slate-500 uppercase mb-2">Full Name / Business Owner Name</label>
            <input
              id="fullName"
              type="text"
              required
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              placeholder="e.g. Ramesh Kumar"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>

          <div>
            <label htmlFor="email" className="block text-xs font-bold text-slate-500 uppercase mb-2">Email Address</label>
            <input
              id="email"
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="e.g. owner@petalbakery.com"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>

          <div>
            <label htmlFor="city" className="block text-xs font-bold text-slate-500 uppercase mb-2">City</label>
            <input
              id="city"
              type="text"
              required
              value={city}
              onChange={(e) => setCity(e.target.value)}
              placeholder="e.g. Bangalore"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>

          <div>
            <label htmlFor="password" className="block text-xs font-bold text-slate-500 uppercase mb-2">Password</label>
            <input
              id="password"
              type="password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="•••••••• (min 6 characters)"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>

          <div>
            <label className="block text-xs font-bold text-slate-500 uppercase mb-2">Account Role</label>
            <div className="grid grid-cols-2 gap-3">
              <button
                type="button"
                onClick={() => setRole('customer')}
                className={`py-3 font-bold text-sm rounded-xl border transition-all ${
                  role === 'customer'
                    ? 'border-[#FF6B35] bg-[#FF6B35]/5 text-[#FF6B35]'
                    : 'border-slate-200 hover:bg-slate-50 text-slate-600'
                }`}
              >
                🛍️ Customer
              </button>
              <button
                type="button"
                onClick={() => setRole('business_owner')}
                className={`py-3 font-bold text-sm rounded-xl border transition-all ${
                  role === 'business_owner'
                    ? 'border-[#FF6B35] bg-[#FF6B35]/5 text-[#FF6B35]'
                    : 'border-slate-200 hover:bg-slate-50 text-slate-600'
                }`}
              >
                📢 Business Owner
              </button>
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-[#FF6B35] hover:bg-[#E8551E] text-white py-3.5 font-bold rounded-xl shadow-lg shadow-[#FF6B35]/20 transition-all hover:-translate-y-0.5 pt-2"
          >
            {loading ? 'Creating Account...' : 'Sign Up'}
          </button>
        </form>

        <p className="text-center text-sm font-semibold text-slate-500">
          Already have an account?{' '}
          <Link href="/login" className="text-[#FF6B35] hover:underline">
            Log In
          </Link>
        </p>

      </div>
    </div>
  );
}
