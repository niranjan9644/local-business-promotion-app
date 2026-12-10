'use client';

import React, { useState } from 'react';
import { useRouter } from 'next/navigation';

const FAQS = [
  {
    q: 'How do I claim a flash deal?',
    a: 'Simply tap on any active flash deal from the Deals feed, review the terms, and press "Claim This Deal". You will receive an instant digital voucher and earn +10 loyalty points.',
  },
  {
    q: 'How do I redeem my discount at the store?',
    a: 'When you visit the local merchant, show your claimed deal voucher or QR code on your phone during checkout. The merchant scans it and applies your discount immediately.',
  },
  {
    q: 'How does live GPS location work?',
    a: 'LocalBoost uses real browser geolocation and reverse-geocoding via OpenStreetMap/Nominatim to calculate precise distance and driving/walking directions to nearby businesses.',
  },
  {
    q: 'How do loyalty tiers work?',
    a: 'You earn points for every deal claimed (+10 pts) and review posted. As your points grow, you advance from Bronze (0 pts) to Silver (500 pts), Gold (1500 pts), and Platinum (5000 pts) with exclusive perks!',
  },
  {
    q: 'How can a business join LocalBoost?',
    a: 'Create an account and select "Business Owner". You can post flash deals within seconds and access real-time visitor analytics, QR voucher scanning, and revenue payouts.',
  },
];

export default function HelpPage() {
  const router = useRouter();
  const [openIdx, setOpenIdx] = useState<number | null>(0);

  return (
    <div className="min-h-screen bg-[#FBF7F0] pb-8">
      <div className="navy-header px-5 pt-12 pb-5">
        <div className="flex items-center gap-3">
          <button
            onClick={() => router.back()}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <div>
            <h1 className="text-white font-black text-[18px]">Help & Support</h1>
            <p className="text-white/60 text-[11px]">Frequently asked questions & assistance</p>
          </div>
        </div>
      </div>

      <div className="px-4 py-4 space-y-3">
        <div className="app-card bg-[#12122B] text-white border-none">
          <h3 className="font-black text-[16px] text-white">Need personal assistance?</h3>
          <p className="text-[12px] text-white/70 mt-1">
            Our local support team is ready to help you 24/7.
          </p>
          <a
            href="mailto:support@localboost.app"
            className="mt-3 inline-block px-4 py-2 bg-[#F0632E] text-white text-[12px] font-black rounded-xl"
          >
            ✉️ Contact Support
          </a>
        </div>

        <div className="pt-2">
          <span className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest px-1">
            Frequently Asked Questions
          </span>
        </div>

        {FAQS.map((faq, i) => (
          <div key={i} className="app-card">
            <button
              onClick={() => setOpenIdx(openIdx === i ? null : i)}
              className="w-full text-left flex justify-between items-center font-black text-[14px] text-[#111827]"
            >
              <span>{faq.q}</span>
              <span className="text-[#F0632E] text-lg">{openIdx === i ? '−' : '+'}</span>
            </button>
            {openIdx === i && (
              <p className="text-[12.5px] text-[#6B7280] mt-3 leading-relaxed border-t border-[#F3F4F6] pt-3">
                {faq.a}
              </p>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
