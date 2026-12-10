'use client';

import React, { useState, useEffect, useRef, Suspense } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import Link from 'next/link';
import { callSendOtpEmail, callVerifyOtpEmail } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';

function maskEmail(email: string): string {
  if (!email || !email.includes('@')) return email;
  const [local, domain] = email.split('@');
  if (local.length <= 2) return `${local[0] || ''}•••@${domain}`;
  return `${local.slice(0, 2)}•••${local[local.length - 1]}@${domain}`;
}

function VerifyEmailContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const { user, profile, refreshProfile } = useAuth();

  const initialEmail = searchParams.get('email') || user?.email || '';
  const redirectTarget = searchParams.get('next') || '';

  const [email, setEmail] = useState(initialEmail);
  const [digits, setDigits] = useState<string[]>(['', '', '', '', '', '']);
  const [verifying, setVerifying] = useState(false);
  const [resending, setResending] = useState(false);
  const [error, setError] = useState('');
  const [infoMessage, setInfoMessage] = useState('');
  const [verified, setVerified] = useState(false);
  const [cooldown, setCooldown] = useState(60);

  const inputRefs = useRef<Array<HTMLInputElement | null>>([]);

  useEffect(() => {
    if (!email && user?.email) {
      setEmail(user.email);
    }
  }, [user, email]);

  useEffect(() => {
    if (cooldown <= 0) return;
    const timer = setInterval(() => {
      setCooldown((prev) => (prev <= 1 ? 0 : prev - 1));
    }, 1000);
    return () => clearInterval(timer);
  }, [cooldown]);

  const handleDigitChange = (index: number, rawValue: string) => {
    const cleaned = rawValue.replace(/\D/g, '');
    if (cleaned.length > 1) {
      // Handle paste across boxes
      const next = [...digits];
      for (let i = 0; i < 6 && index + i < 6; i++) {
        next[index + i] = cleaned[i] || '';
      }
      setDigits(next);
      const focusIdx = Math.min(5, index + cleaned.length);
      inputRefs.current[focusIdx]?.focus();
      return;
    }

    const next = [...digits];
    next[index] = cleaned;
    setDigits(next);
    if (cleaned && index < 5) {
      inputRefs.current[index + 1]?.focus();
    }
  };

  const handleKeyDown = (index: number, e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Backspace' && !digits[index] && index > 0) {
      inputRefs.current[index - 1]?.focus();
    }
  };

  // Real backend call to Firebase Cloud Function: verifyOtpEmail
  const confirmWebEmailVerification = async (e: React.FormEvent) => {
    e.preventDefault();
    const code = digits.join('');
    if (!email.trim()) {
      setError('Email address is missing. Please return to registration.');
      return;
    }
    if (code.length !== 6) {
      setError('Please enter all 6 digits of your verification code.');
      return;
    }

    setError('');
    setInfoMessage('');
    setVerifying(true);
    try {
      await callVerifyOtpEmail(email.trim().toLowerCase(), code);
      await refreshProfile();
      setVerified(true);
    } catch (err: any) {
      const msg =
        err?.message ||
        'Incorrect or expired code. Please check your email and try again.';
      setError(msg.replace(/^FirebaseError:\s*/i, ''));
    } finally {
      setVerifying(false);
    }
  };

  // Real backend call to Firebase Cloud Function: sendOtpEmail
  const resendWebEmailVerification = async () => {
    if (cooldown > 0 || resending) return;
    if (!email.trim()) {
      setError('Please enter a valid email address first.');
      return;
    }

    setError('');
    setInfoMessage('');
    setResending(true);
    try {
      await callSendOtpEmail(email.trim().toLowerCase());
      setInfoMessage('A new 6-digit verification code has been sent to your email.');
      setCooldown(60);
      setDigits(['', '', '', '', '', '']);
      inputRefs.current[0]?.focus();
    } catch (err: any) {
      const msg =
        err?.message || 'Failed to resend verification email. Please try again.';
      setError(msg.replace(/^FirebaseError:\s*/i, ''));
    } finally {
      setResending(false);
    }
  };

  const continueDestination =
    redirectTarget ||
    (profile?.role === 'business_owner' ? '/merchant/dashboard' : '/');

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
      <div className="navy-header px-5 py-6">
        <div className="max-w-md mx-auto flex items-center gap-3">
          <button
            onClick={() => router.back()}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <h1 className="text-white font-black text-[20px]">Email OTP Verification</h1>
        </div>
      </div>

      <div className="flex-1 px-4 py-8 max-w-md mx-auto w-full">
        {verified ? (
          <div className="app-card text-center py-8 px-6 space-y-4">
            <div className="w-16 h-16 rounded-full bg-[rgba(16,185,129,0.15)] text-[#10B981] flex items-center justify-center text-3xl mx-auto">
              ✓
            </div>
            <h2 className="text-[22px] font-black text-[#111827]">Email Verified!</h2>
            <p className="text-[13px] text-[#6B7280]">
              Your email <strong className="text-[#111827]">{email}</strong> has been verified.
            </p>
            <button
              onClick={() => router.push(continueDestination)}
              className="btn-primary"
            >
              Continue to LocalBoost →
            </button>
          </div>
        ) : (
          <form onSubmit={confirmWebEmailVerification} className="app-card text-center py-7 px-5">
            <div className="w-16 h-16 rounded-full bg-[rgba(240,99,46,0.12)] text-[#F0632E] flex items-center justify-center text-3xl mx-auto mb-4">
              ✉️
            </div>
            <h2 className="text-[20px] font-black text-[#111827]">Enter Verification Code</h2>
            <p className="text-[13px] text-[#6B7280] mt-1.5">
              Enter the 6-digit code sent to your email
            </p>
            <div className="text-[15px] font-bold text-[#F0632E] mt-1 mb-5">
              {email ? maskEmail(email) : 'your email'}
            </div>

            {!initialEmail && (
              <div className="mb-4 text-left">
                <label className="block text-[11px] font-bold text-[#6B7280] mb-1">
                  Email Address
                </label>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@example.com"
                  required
                  className="w-full px-3 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
                />
              </div>
            )}

            <div className="flex gap-2 justify-center mb-4">
              {digits.map((digit, idx) => (
                <input
                  key={idx}
                  ref={(el) => {
                    inputRefs.current[idx] = el;
                  }}
                  type="text"
                  inputMode="numeric"
                  maxLength={6}
                  value={digit}
                  onChange={(e) => handleDigitChange(idx, e.target.value)}
                  onKeyDown={(e) => handleKeyDown(idx, e)}
                  aria-label={`OTP digit ${idx + 1}`}
                  className="w-11 h-12 text-center text-[20px] font-black rounded-xl border border-[#E5E7EB] bg-white text-[#111827] outline-none focus:border-[#F0632E]"
                />
              ))}
            </div>

            {error && (
              <div className="flash-error mb-4 text-left" role="alert">
                {error}
              </div>
            )}
            {infoMessage && (
              <div className="flash-success mb-4 text-left">{infoMessage}</div>
            )}

            <button type="submit" className="btn-primary" disabled={verifying}>
              {verifying ? 'Verifying…' : 'Verify Code →'}
            </button>

            <div className="mt-4 text-[13px] text-[#6B7280]">
              Didn&apos;t receive code?{' '}
              <button
                type="button"
                disabled={cooldown > 0 || resending}
                onClick={resendWebEmailVerification}
                className="font-bold text-[#F0632E] disabled:opacity-50"
              >
                {resending
                  ? 'Sending…'
                  : cooldown > 0
                  ? `Resend in ${cooldown}s`
                  : 'Resend Verification Email'}
              </button>
            </div>

            <div className="mt-4 pt-3 border-t border-[#F3F4F6]">
              <Link
                href={continueDestination}
                className="text-xs font-bold text-[#6B7280] hover:text-[#111827]"
              >
                Skip for now →
              </Link>
            </div>
          </form>
        )}
      </div>
    </div>
  );
}

export default function VerifyEmailPage() {
  return (
    <Suspense
      fallback={
        <div className="min-h-screen bg-[#FBF7F0] flex items-center justify-center">
          <div className="skeleton w-72 h-64 rounded-3xl" />
        </div>
      }
    >
      <VerifyEmailContent />
    </Suspense>
  );
}
