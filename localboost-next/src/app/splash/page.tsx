'use client';

import React from 'react';
import Link from 'next/link';

export default function SplashPage() {
  return (
    <div
      className="min-h-screen flex flex-col items-center justify-center px-6 text-center text-white"
      style={{
        background: 'linear-gradient(180deg, var(--navy-start) 0%, var(--navy-end) 100%)',
      }}
    >
      <div className="max-w-sm w-full space-y-6">
        <div className="w-20 h-20 rounded-3xl bg-[#F0632E] mx-auto flex items-center justify-center text-5xl shadow-2xl shadow-[#F0632E]/40">
          ⚡
        </div>
        <div>
          <h1 className="text-[32px] font-black tracking-tight">Local|Boost</h1>
          <p className="text-[14px] text-white/80 mt-2">
            Hyperlocal Deals &amp; Real Location Platform
          </p>
        </div>
        <div className="pt-4 space-y-3">
          <Link href="/" className="btn-primary shadow-lg shadow-[#F0632E]/30">
            Launch App →
          </Link>
          <Link
            href="/onboarding"
            className="block w-full py-3 rounded-xl bg-white/10 hover:bg-white/15 border border-white/15 text-sm font-bold text-white transition-colors"
          >
            See How It Works
          </Link>
        </div>
      </div>
    </div>
  );
}
