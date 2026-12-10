// src/components/Footer.tsx
'use client';

import React from 'react';
import Link from 'next/link';

export default function Footer() {
  return (
    <footer className="hidden md:block bg-[#12122B] text-white border-t border-white/10 mt-16">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-14 pb-10">
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-10">
          {/* Brand Col */}
          <div className="lg:col-span-2 space-y-4">
            <div className="flex items-center gap-2.5">
              <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-[#F0632E] to-[#FF8C00] flex items-center justify-center text-white text-xl font-black shadow-lg shadow-[#F0632E]/30">
                ⚡
              </div>
              <span className="font-black text-[22px] tracking-tight text-white">
                Local<span className="text-[#F0632E]">|Boost</span>
              </span>
            </div>
            <p className="text-sm text-white/85 max-w-sm leading-relaxed">
              Hyperlocal Deals &amp; Real Location Platform — connecting shoppers with nearby
              businesses, flash deals, loyalty rewards, and OSRM walking directions.
            </p>
            <div className="flex items-center gap-3 pt-2 text-xs text-white/80">
              <span className="flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/10 border border-white/15">
                <span className="w-2 h-2 rounded-full bg-[#10B981] animate-pulse" />
                <span>Live Firestore &amp; Geohash</span>
              </span>
              <span className="flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/10 border border-white/15">
                <span>🗺️ Leaflet &amp; OSRM</span>
              </span>
            </div>
          </div>

          {/* Col 2: Discover */}
          <div className="space-y-3">
            <h4 className="font-black text-xs uppercase tracking-wider text-[#F0632E]">
              Discover
            </h4>
            <ul className="space-y-2.5 text-xs text-white/70">
              <li>
                <Link href="/deals" className="hover:text-white transition-colors">
                  🔥 Flash Deals
                </Link>
              </li>
              <li>
                <Link href="/explore" className="hover:text-white transition-colors">
                  📍 Explore Map
                </Link>
              </li>
              <li>
                <Link href="/categories" className="hover:text-white transition-colors">
                  🏷️ Categories Directory
                </Link>
              </li>
              <li>
                <Link href="/search" className="hover:text-white transition-colors">
                  🔍 Search &amp; Filter
                </Link>
              </li>
              <li>
                <Link href="/loyalty" className="hover:text-white transition-colors">
                  🎁 Loyalty Stamp Wallet
                </Link>
              </li>
            </ul>
          </div>

          {/* Col 3: For Business */}
          <div className="space-y-3">
            <h4 className="font-black text-xs uppercase tracking-wider text-[#D4AF37]">
              Merchant Console
            </h4>
            <ul className="space-y-2.5 text-xs text-white/70">
              <li>
                <Link href="/merchant/dashboard" className="hover:text-white transition-colors">
                  📊 Merchant Dashboard
                </Link>
              </li>
              <li>
                <Link href="/merchant/deals/new" className="hover:text-white transition-colors">
                  🚀 Create Flash Deal
                </Link>
              </li>
              <li>
                <Link href="/merchant/scanner" className="hover:text-white transition-colors">
                  📷 QR Voucher Scanner
                </Link>
              </li>
              <li>
                <Link href="/merchant/analytics" className="hover:text-white transition-colors">
                  📈 Analytics &amp; Insights
                </Link>
              </li>
              <li>
                <Link href="/merchant/payouts" className="hover:text-white transition-colors">
                  💰 Revenue &amp; Payouts
                </Link>
              </li>
              <li>
                <Link href="/merchant/subscriptions" className="hover:text-white transition-colors">
                  💎 Subscription Plans
                </Link>
              </li>
            </ul>
          </div>

          {/* Col 4: Account & Info */}
          <div className="space-y-3">
            <h4 className="font-black text-xs uppercase tracking-wider text-white/90">
              Account &amp; Info
            </h4>
            <ul className="space-y-2.5 text-xs text-white/70">
              <li>
                <Link href="/profile" className="hover:text-white transition-colors">
                  👤 My Profile
                </Link>
              </li>
              <li>
                <Link href="/addresses" className="hover:text-white transition-colors">
                  📍 Saved Addresses
                </Link>
              </li>
              <li>
                <Link href="/notifications" className="hover:text-white transition-colors">
                  🔔 Notifications Hub
                </Link>
              </li>
              <li>
                <Link href="/about" className="hover:text-white transition-colors">
                  ℹ️ About LocalBoost
                </Link>
              </li>
              <li>
                <Link href="/help" className="hover:text-white transition-colors">
                  ❓ Help Center
                </Link>
              </li>
            </ul>
          </div>
        </div>

        {/* Bottom Bar */}
        <div className="mt-10 pt-6 border-t border-white/15 flex flex-col sm:flex-row items-center justify-between gap-4 text-xs text-white/75">
          <p>© {new Date().getFullYear()} LocalBoost. All rights reserved.</p>
          <div className="flex items-center gap-6">
            <span>🛡️ Firebase Cloud &amp; Firestore</span>
            <span>🗺️ MapTiler, Leaflet &amp; OSRM</span>
          </div>
        </div>
      </div>
    </footer>
  );
}
