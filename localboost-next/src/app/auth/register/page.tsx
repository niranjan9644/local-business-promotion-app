'use client';

import React, { useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { createUserWithEmailAndPassword, updateProfile } from 'firebase/auth';
import { doc, setDoc, getDoc, serverTimestamp } from 'firebase/firestore';
import { auth, db, callSendOtpEmail } from '@/lib/firebase';

type Role = 'customer' | 'business_owner';

export default function RegisterPage() {
  const router = useRouter();
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [businessName, setBusinessName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<Role>('customer');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  // Creates account, writes Firestore documents, and triggers real sendOtpEmail Cloud Function
  const triggerEmailVerification = async (e: React.FormEvent) => {
    e.preventDefault();
    if (password.length < 6) {
      setError('Password must be at least 6 characters.');
      return;
    }
    setError('');
    setLoading(true);
    try {
      const cleanEmail = email.trim().toLowerCase();
      const cred = await createUserWithEmailAndPassword(auth, cleanEmail, password);
      const fullName = `${firstName.trim()} ${lastName.trim()}`.trim();
      await updateProfile(cred.user, { displayName: fullName });

      // Create Firestore user document
      await setDoc(doc(db, 'users', cred.user.uid), {
        firstName: firstName.trim(),
        lastName: lastName.trim(),
        username: `${firstName}${lastName}`.toLowerCase().replace(/\s/g, ''),
        email: cleanEmail,
        phone: phone.trim(),
        role,
        emailVerified: false,
        loyaltyPoints: 0,
        dealsUsed: 0,
        totalSaved: 0,
        reviewsCount: 0,
        createdAt: serverTimestamp(),
      });

      // If merchant account, create business document ONCE at /businesses/{uid}
      if (role === 'business_owner') {
        const bizRef = doc(db, 'businesses', cred.user.uid);
        const existingBiz = await getDoc(bizRef);
        if (!existingBiz.exists()) {
          await setDoc(bizRef, {
            ownerUid: cred.user.uid,
            name: businessName.trim() || `${firstName.trim()}'s Business`,
            email: cleanEmail,
            phone: phone.trim(),
            category: 'Food',
            status: 'active',
            claimed: true,
            source: 'merchant',
            subscriptionPlan: 'Free',
            ratingAvg: 0,
            ratingCount: 0,
            createdAt: serverTimestamp(),
          });
        }
      }

      // Send real OTP via Firebase Cloud Function sendOtpEmail
      try {
        await callSendOtpEmail(cleanEmail);
      } catch (otpErr: any) {
        console.error('[sendOtpEmail] failed:', otpErr);
        // Navigate to OTP screen with error query or show real error
        setError(
          otpErr?.message
            ? `Account created, but sending verification email failed: ${otpErr.message}`
            : 'Account created, but verification email failed to send. You can retry on the verification screen.'
        );
      }

      const nextPath = role === 'business_owner' ? '/merchant/dashboard' : '/';
      router.push(
        `/auth/verify-email?email=${encodeURIComponent(cleanEmail)}&next=${encodeURIComponent(nextPath)}`
      );
    } catch (err: any) {
      const code = err?.code ?? '';
      if (code === 'auth/email-already-in-use') {
        setError('That email is already registered. Please sign in.');
      } else {
        setError(err?.message ?? 'Registration failed. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
      <div
        className="flex flex-col items-center justify-center text-white py-12 px-5"
        style={{ background: 'linear-gradient(180deg,#12122B 0%,#1A1A3D 100%)' }}
      >
        <div className="w-14 h-14 bg-[#F0632E] rounded-2xl flex items-center justify-center text-2xl mb-3 shadow-lg">
          ⚡
        </div>
        <h1 className="text-[24px] font-black text-center">Welcome to LocalBoost 👋</h1>
        <p className="text-white/60 text-sm mt-1">Create your account &amp; verify via Email OTP</p>
      </div>

      <div className="flex-1 px-5 py-6 max-w-md mx-auto w-full">
        {error && <div className="flash-error mb-4">{error}</div>}

        {/* Role picker */}
        <div className="flex gap-3 mb-5">
          {(['customer', 'business_owner'] as const).map((r) => (
            <button
              type="button"
              key={r}
              onClick={() => setRole(r)}
              className={`flex-1 py-3 rounded-xl border-2 font-bold text-[13px] transition-colors ${
                role === r
                  ? 'border-[#F0632E] bg-[rgba(240,99,46,0.08)] text-[#F0632E]'
                  : 'border-[#E5E7EB] bg-white text-[#6B7280]'
              }`}
            >
              {r === 'customer' ? '🛒 Customer' : '🏪 Business Owner'}
            </button>
          ))}
        </div>

        <form onSubmit={triggerEmailVerification} className="space-y-4">
          <div className="flex gap-3">
            <div className="flex-1">
              <label className="block text-[12px] font-bold text-[#6B7280] mb-1">First Name</label>
              <input
                type="text"
                value={firstName}
                onChange={(e) => setFirstName(e.target.value)}
                placeholder="Arjun"
                required
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
              />
            </div>
            <div className="flex-1">
              <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Last Name</label>
              <input
                type="text"
                value={lastName}
                onChange={(e) => setLastName(e.target.value)}
                placeholder="Kumar"
                required
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
              />
            </div>
          </div>

          {role === 'business_owner' && (
            <div>
              <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
                Business Name
              </label>
              <input
                type="text"
                value={businessName}
                onChange={(e) => setBusinessName(e.target.value)}
                placeholder="e.g. Brew & Bloom Coffee"
                required
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
              />
            </div>
          )}

          <div>
            <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Email Address</label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@example.com"
              required
              className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
            />
          </div>
          <div>
            <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Phone Number</label>
            <input
              type="tel"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              placeholder="+91 98765 43210"
              className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
            />
          </div>
          <div>
            <label className="block text-[12px] font-bold text-[#6B7280] mb-1">Password</label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Minimum 6 characters"
              required
              className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
            />
          </div>
          <button type="submit" className="btn-primary" disabled={loading}>
            {loading ? 'Creating account & sending OTP…' : 'Create Account & Send Verification Email →'}
          </button>
        </form>

        <p className="text-center text-[13px] text-[#6B7280] mt-5">
          Already have an account?{' '}
          <Link href="/auth/login" className="font-bold text-[#F0632E]">
            Sign In
          </Link>
        </p>
      </div>
    </div>
  );
}
