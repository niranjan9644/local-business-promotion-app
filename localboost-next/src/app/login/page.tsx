'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { supabase } from '@/lib/supabase';
import { useToast } from '@/components/Providers';

export default function LoginPage() {
  const router = useRouter();
  const { showToast } = useToast();
  
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      const { data, error } = await supabase.auth.signInWithPassword({
        email,
        password,
      });

      if (error) {
        showToast(error.message, 'error');
      } else if (data?.user) {
        showToast('Welcome back to LocalBoost!', 'success');
        
        // Fetch user profile to check role and redirect
        const { data: profile } = await supabase
          .from('profiles')
          .select('role')
          .eq('id', data.user.id)
          .single();

        if (profile?.role === 'business_owner') {
          router.push('/dashboard');
        } else {
          router.push('/');
        }
      }
    } catch (err: any) {
      showToast(err.message || 'Login failed', 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 px-4 sm:px-6 lg:px-8 py-20">
      <div className="max-w-md w-full bg-white p-8 rounded-3xl border border-slate-100 shadow-xl space-y-6">
        
        <div className="text-center space-y-2">
          <h2 className="text-3xl font-extrabold text-[#1A1A2E]">Sign In</h2>
          <p className="text-slate-500 font-medium text-sm">Enter your credentials to manage your LocalBoost account.</p>
        </div>

        <form onSubmit={handleLogin} className="space-y-4">
          <div>
            <label htmlFor="email" className="block text-xs font-bold text-slate-500 uppercase mb-2">Email Address</label>
            <input
              id="email"
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="owner@mybusiness.com"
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
              placeholder="••••••••"
              className="w-full border border-slate-200 rounded-xl px-4 py-3 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
            />
          </div>

          <div className="flex items-center justify-between text-xs font-bold pt-2">
            <span className="text-slate-400">Default: customer@localboost.com</span>
            <Link href="#" className="text-[#FF6B35] hover:underline">Forgot Password?</Link>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-[#FF6B35] hover:bg-[#E8551E] text-white py-3.5 font-bold rounded-xl shadow-lg shadow-[#FF6B35]/20 transition-all hover:-translate-y-0.5"
          >
            {loading ? 'Signing In...' : 'Login'}
          </button>
        </form>

        <p className="text-center text-sm font-semibold text-slate-500">
          New to LocalBoost?{' '}
          <Link href="/signup" className="text-[#FF6B35] hover:underline">
            Create an Account
          </Link>
        </p>

      </div>
    </div>
  );
}
