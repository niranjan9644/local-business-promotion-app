'use client';

import React, { useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import {
  signInWithEmailAndPassword,
  sendPasswordResetEmail,
  GoogleAuthProvider,
  signInWithPopup,
} from 'firebase/auth';
import { auth, db } from '@/lib/firebase';
import { doc, getDoc } from 'firebase/firestore';
import { normalizeRole } from '@/context/AuthContext';

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [resetSent, setResetSent] = useState(false);
  const [showReset, setShowReset] = useState(false);
  const [resetEmail, setResetEmail] = useState('');

  const login = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const cred = await signInWithEmailAndPassword(auth, email, password);
      const [userSnap, bizSnap] = await Promise.all([
        getDoc(doc(db, 'users', cred.user.uid)),
        getDoc(doc(db, 'businesses', cred.user.uid)),
      ]);
      const role = normalizeRole(
        userSnap.exists() ? userSnap.data().role : bizSnap.data()?.role,
        bizSnap.exists()
      );
      router.push(role === 'business_owner' ? '/merchant/dashboard' : '/');
    } catch (err: any) {
      const code = err?.code ?? '';
      if (code === 'auth/user-not-found' || code === 'auth/invalid-credential') {
        setError('No account found. Please check your email.');
      } else if (code === 'auth/wrong-password') {
        setError('Incorrect password. Use Forgot Password to reset.');
      } else {
        setError(err?.message ?? 'Sign in failed. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const googleLogin = async () => {
    setError('');
    try {
      const provider = new GoogleAuthProvider();
      const cred = await signInWithPopup(auth, provider);
      const [userSnap, bizSnap] = await Promise.all([
        getDoc(doc(db, 'users', cred.user.uid)),
        getDoc(doc(db, 'businesses', cred.user.uid)),
      ]);
      const role = normalizeRole(
        userSnap.exists() ? userSnap.data().role : bizSnap.data()?.role,
        bizSnap.exists()
      );
      router.push(role === 'business_owner' ? '/merchant/dashboard' : '/');
    } catch (err: any) {
      setError(err?.message ?? 'Google sign-in failed.');
    }
  };

  const sendReset = async () => {
    if (!resetEmail) { setError('Enter your email address.'); return; }
    try {
      await sendPasswordResetEmail(auth, resetEmail);
      setResetSent(true);
      setError('');
    } catch (err: any) {
      setError(err?.message ?? 'Could not send reset email.');
    }
  };

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
      {/* Navy header */}
      <div
        className="flex flex-col items-center justify-center text-white py-16 px-5"
        style={{ background: 'linear-gradient(180deg,#12122B 0%,#1A1A3D 100%)' }}
      >
        <div className="w-16 h-16 bg-[#F0632E] rounded-2xl flex items-center justify-center text-3xl mb-4 shadow-lg">⚡</div>
        <h1 className="text-[26px] font-black">Welcome Back</h1>
        <p className="text-white/60 text-sm mt-1">Sign in to LocalBoost</p>
      </div>

      {/* Form */}
      <div className="flex-1 px-5 py-6 max-w-md mx-auto w-full">
        {!showReset ? (
          <>
            {error && <div className="flash-error mb-4">{error}</div>}
            <form onSubmit={login} className="space-y-4">
              <div>
                <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Email Address</label>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@example.com"
                  required
                  className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-[#111827] text-sm outline-none focus:border-[#F0632E]"
                />
              </div>
              <div>
                <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Password</label>
                <input
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="••••••••"
                  required
                  className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-[#111827] text-sm outline-none focus:border-[#F0632E]"
                />
              </div>
              <button
                type="button"
                onClick={() => { setShowReset(true); setResetEmail(email); setError(''); }}
                className="text-[12px] font-bold text-[#F0632E] text-right w-full"
              >
                Forgot Password?
              </button>
              <button type="submit" className="btn-primary" disabled={loading}>
                {loading ? 'Signing in…' : 'Sign In →'}
              </button>
            </form>

            <div className="flex items-center gap-3 my-5">
              <div className="flex-1 h-px bg-[#E5E7EB]" />
              <span className="text-[12px] text-[#6B7280]">or continue with</span>
              <div className="flex-1 h-px bg-[#E5E7EB]" />
            </div>

            <button
              onClick={googleLogin}
              className="w-full flex items-center justify-center gap-3 py-3 bg-white border border-[#E5E7EB] rounded-xl text-[14px] font-bold text-[#111827] hover:bg-[#F9F9F9] transition-colors"
            >
              <svg width="20" height="20" viewBox="0 0 48 48"><path fill="#4285F4" d="M44.5 20H24v8.5h11.9C34.6 33.7 30.1 37 24 37c-7.2 0-13-5.8-13-13s5.8-13 13-13c3.1 0 5.9 1.1 8.1 2.9l6.1-6.1C34.6 5.1 29.6 3 24 3 12.4 3 3 12.4 3 24s9.4 21 21 21c11.7 0 20.5-8.2 20.5-20 0-1.3-.1-2.7-.2-4z"/><path fill="#EA4335" d="M6.3 14.7l7 5.1C15.2 16 19.2 13 24 13c3.1 0 5.9 1.1 8.1 2.9l6.1-6.1C34.6 5.1 29.6 3 24 3 15.8 3 8.7 7.8 6.3 14.7z"/><path fill="#FBBC05" d="M24 45c5.5 0 10.5-1.9 14.4-5.1l-6.7-5.5C29.8 36.1 27.1 37 24 37c-6.1 0-10.6-3.3-11.9-8.5l-7 5.4C8 40.5 15.4 45 24 45z"/><path fill="#34A853" d="M44.5 20H24v8.5h11.9c-.9 2.9-2.9 5.2-5.7 6.8l6.7 5.5C41.5 37.5 44.5 31.3 44.5 24c0-1.3-.1-2.7-.2-4z"/></svg>
              Sign in with Google
            </button>

            <p className="text-center text-[13px] text-[#6B7280] mt-5">
              Don&apos;t have an account?{' '}
              <Link href="/auth/register" className="font-bold text-[#F0632E]">Sign Up</Link>
            </p>
          </>
        ) : (
          /* Forgot Password Flow */
          <div>
            <button onClick={() => { setShowReset(false); setResetSent(false); setError(''); }} className="flex items-center gap-2 text-[13px] font-bold text-[#6B7280] mb-4">
              ← Back to Sign In
            </button>
            <div className="app-card">
              <div className="text-3xl mb-3">🔐</div>
              <h2 className="font-black text-[18px] text-[#111827] mb-1">Reset Password</h2>
              <p className="text-[13px] text-[#6B7280] mb-4">Enter your email and we&apos;ll send a reset link.</p>
              {error && <div className="flash-error mb-3">{error}</div>}

              {resetSent ? (
                <div className="flash-success">
                  ✅ Reset email sent to <strong>{resetEmail}</strong>. Check your inbox.
                </div>
              ) : (
                <>
                  <input
                    type="email"
                    value={resetEmail}
                    onChange={(e) => setResetEmail(e.target.value)}
                    placeholder="you@example.com"
                    className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E] mb-3"
                  />
                  <button className="btn-primary" onClick={sendReset}>Send Reset Link →</button>
                </>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
