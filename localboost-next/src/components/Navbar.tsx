// src/components/Navbar.tsx
'use client';

import React, { useState, useEffect, useRef } from 'react';
import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { reverseGeocode, searchLocation } from '@/lib/geo';

export default function Navbar() {
  const pathname = usePathname();
  const router = useRouter();
  const { user, profile, signOut } = useAuth();

  const [locationName, setLocationName] = useState('Set your location');
  const [showLocationModal, setShowLocationModal] = useState(false);
  const [showUserMenu, setShowUserMenu] = useState(false);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [locationSearchInput, setLocationSearchInput] = useState('');
  const [locationSearchResults, setLocationSearchResults] = useState<
    Array<{ lat: number; lng: number; display: string }>
  >([]);
  const [locSearchLoading, setLocSearchLoading] = useState(false);
  const [gpsLoading, setGpsLoading] = useState(false);
  const [gpsError, setGpsError] = useState('');

  const modalRef = useRef<HTMLDivElement>(null);
  const userMenuRef = useRef<HTMLDivElement>(null);

  const syncLocationFromStorage = () => {
    const saved = localStorage.getItem('lb_location');
    if (saved) {
      try {
        const parsed = JSON.parse(saved);
        if (parsed.address) {
          setLocationName(parsed.address);
          return;
        }
      } catch (_) {}
    }
    setLocationName('Set your location');
  };

  useEffect(() => {
    syncLocationFromStorage();
    window.addEventListener('lb-location-changed', syncLocationFromStorage);
    window.addEventListener('storage', syncLocationFromStorage);
    return () => {
      window.removeEventListener('lb-location-changed', syncLocationFromStorage);
      window.removeEventListener('storage', syncLocationFromStorage);
    };
  }, []);

  useEffect(() => {
    if (!locationSearchInput || locationSearchInput.trim().length < 3) {
      setLocationSearchResults([]);
      return;
    }
    const timer = setTimeout(async () => {
      setLocSearchLoading(true);
      try {
        const res = await searchLocation(locationSearchInput);
        setLocationSearchResults(res);
      } catch (_) {
        setLocationSearchResults([]);
      } finally {
        setLocSearchLoading(false);
      }
    }, 400);
    return () => clearTimeout(timer);
  }, [locationSearchInput]);

  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (modalRef.current && !modalRef.current.contains(e.target as Node)) {
        setShowLocationModal(false);
      }
      if (userMenuRef.current && !userMenuRef.current.contains(e.target as Node)) {
        setShowUserMenu(false);
      }
    }
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const applyLocation = (lat: number, lng: number, address: string) => {
    localStorage.setItem('lb_location', JSON.stringify({ lat, lng, address }));
    setLocationName(address);
    setShowLocationModal(false);
    window.dispatchEvent(new Event('lb-location-changed'));
  };

  const handleSelectCustomLocation = (item: { lat: number; lng: number; display: string }) => {
    const parts = item.display.split(', ');
    const shortName = parts.slice(0, 3).join(', ');
    localStorage.setItem(
      'lb_pending_location',
      JSON.stringify({ lat: item.lat, lng: item.lng, address: shortName })
    );
    setShowLocationModal(false);
    router.push('/location/confirm');
  };

  const handleUseCurrentLocation = () => {
    if (!('geolocation' in navigator)) {
      setGpsError('Geolocation is not supported in this browser.');
      return;
    }
    setGpsError('');
    setGpsLoading(true);
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        const { latitude: lat, longitude: lng } = pos.coords;
        const addr = await reverseGeocode(lat, lng);
        applyLocation(lat, lng, addr);
        setGpsLoading(false);
      },
      (err) => {
        setGpsLoading(false);
        setGpsError(
          err.code === err.PERMISSION_DENIED
            ? 'Location permission denied. Search manually or pick on map.'
            : 'Could not detect GPS location. Please search manually.'
        );
      },
      { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
    );
  };

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (searchQuery.trim()) {
      router.push(`/search?q=${encodeURIComponent(searchQuery.trim())}`);
    }
  };

  const navLinks = [
    { href: '/', label: 'Home' },
    { href: '/deals', label: '🔥 Deals' },
    { href: '/explore', label: '📍 Explore Map' },
    { href: '/categories', label: '🏷️ Categories' },
    { href: '/merchant/dashboard', label: '💼 Console' },
  ];

  return (
    <>
      <header className="sticky top-0 z-40 bg-[#12122B]/95 backdrop-blur-md border-b border-white/10 text-white transition-all">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16 gap-4">
            {/* Left: Brand Logo & Location Switcher */}
            <div className="flex items-center gap-3 sm:gap-5 min-w-0">
              <Link href="/" className="flex items-center gap-2 focus:outline-none group flex-shrink-0">
                <div className="w-9 h-9 rounded-2xl bg-[#F0632E] flex items-center justify-center text-white text-lg font-black shadow-md shadow-[#F0632E]/30 group-hover:scale-105 transition-transform">
                  ⚡
                </div>
                <div className="flex flex-col">
                  <span className="font-black text-lg tracking-tight text-white leading-none">
                    Local<span className="text-[#F0632E]">|Boost</span>
                  </span>
                  <span className="text-[10px] text-white/75 font-bold tracking-wider uppercase leading-tight hidden sm:block">
                    Hyperlocal Deals
                  </span>
                </div>
              </Link>

              {/* Location Selector Pill */}
              <button
                onClick={() => setShowLocationModal(true)}
                className="hidden sm:flex items-center gap-2 px-3 py-1.5 rounded-full bg-white/10 hover:bg-white/15 border border-white/10 text-xs font-bold text-white transition-colors"
                title="Change active location"
              >
                <span className="text-[#F0632E]">📍</span>
                <span className="max-w-[160px] md:max-w-[220px] truncate">{locationName}</span>
                <span className="text-white/50 text-[10px]">▾</span>
              </button>
            </div>

            {/* Middle: Universal Search Bar (Desktop) */}
            <form
              onSubmit={handleSearchSubmit}
              className="hidden md:flex flex-1 max-w-sm relative mx-2"
            >
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search stores, coffee, deals…"
                className="w-full pl-9 pr-4 py-2 rounded-2xl bg-white/15 border border-white/20 text-xs text-white placeholder-white/70 focus:outline-none focus:bg-white/20 focus:border-[#F0632E] transition-all"
              />
              <span className="absolute left-3 top-2.5 text-xs text-white/50">🔍</span>
            </form>

            {/* Center-Right: Navigation Links */}
            <nav className="hidden lg:flex items-center gap-1">
              {navLinks.map((link) => {
                const isActive =
                  link.href === '/' ? pathname === '/' : pathname.startsWith(link.href);
                return (
                  <Link
                    key={link.href}
                    href={link.href}
                    className={`px-3 py-1.5 rounded-xl text-xs font-bold transition-colors whitespace-nowrap ${
                      isActive
                        ? 'bg-[#F0632E] text-white'
                        : 'text-white/90 hover:text-white hover:bg-white/15'
                    }`}
                  >
                    {link.label}
                  </Link>
                );
              })}
            </nav>

            {/* Right: Auth / Profile Button */}
            <div className="flex items-center gap-2.5 flex-shrink-0">
              {user ? (
                <div className="relative" ref={userMenuRef}>
                  <button
                    onClick={() => setShowUserMenu(!showUserMenu)}
                    className="flex items-center gap-2 p-1.5 pr-3 rounded-full bg-white/10 hover:bg-white/15 border border-white/10 transition-colors"
                  >
                    <div className="w-7 h-7 rounded-full bg-[#F0632E] text-white flex items-center justify-center font-black text-xs">
                      {profile?.firstName
                        ? profile.firstName[0].toUpperCase()
                        : user.email
                        ? user.email[0].toUpperCase()
                        : 'U'}
                    </div>
                    <span className="text-xs font-bold text-white hidden sm:block max-w-[100px] truncate">
                      {profile?.firstName || 'Account'}
                    </span>
                    <span className="text-white/50 text-[10px]">▾</span>
                  </button>

                  {showUserMenu && (
                    <div className="absolute right-0 mt-2 w-56 bg-white text-[#111827] rounded-2xl shadow-xl border border-[#E5E7EB] py-2 z-50">
                      <div className="px-4 py-2 border-b border-[#F3F4F6]">
                        <div className="flex items-center justify-between gap-2">
                          <p className="text-xs font-bold text-[#111827] truncate">
                            {profile?.firstName} {profile?.lastName}
                          </p>
                          <span className="text-[9px] font-black uppercase px-1.5 py-0.5 rounded bg-[#12122B] text-white">
                            {profile?.role === 'business_owner' ? 'Merchant' : 'Customer'}
                          </span>
                        </div>
                        <p className="text-[11px] text-[#6B7280] truncate">{user.email}</p>
                        <div className="mt-1 flex items-center gap-1.5 text-[11px] font-bold text-[#F0632E]">
                          <span>⭐</span>
                          <span>{profile?.loyaltyPoints || 0} Loyalty pts</span>
                        </div>
                      </div>

                      <Link
                        href="/profile"
                        onClick={() => setShowUserMenu(false)}
                        className="flex items-center gap-2.5 px-4 py-2 text-xs font-semibold hover:bg-[#F9FAFB]"
                      >
                        <span>👤</span> My Profile
                      </Link>
                      <Link
                        href="/loyalty"
                        onClick={() => setShowUserMenu(false)}
                        className="flex items-center gap-2.5 px-4 py-2 text-xs font-semibold hover:bg-[#F9FAFB]"
                      >
                        <span>🎁</span> Loyalty Stamp Wallet
                      </Link>
                      <Link
                        href="/addresses"
                        onClick={() => setShowUserMenu(false)}
                        className="flex items-center gap-2.5 px-4 py-2 text-xs font-semibold hover:bg-[#F9FAFB]"
                      >
                        <span>📍</span> Saved Addresses
                      </Link>
                      <Link
                        href="/notifications"
                        onClick={() => setShowUserMenu(false)}
                        className="flex items-center gap-2.5 px-4 py-2 text-xs font-semibold hover:bg-[#F9FAFB]"
                      >
                        <span>🔔</span> Notifications
                      </Link>
                      <Link
                        href="/merchant/dashboard"
                        onClick={() => setShowUserMenu(false)}
                        className="flex items-center gap-2.5 px-4 py-2 text-xs font-semibold hover:bg-[#F9FAFB] text-[#F0632E]"
                      >
                        <span>🏪</span> Merchant Console
                      </Link>

                      <div className="border-t border-[#F3F4F6] mt-1 pt-1">
                        <button
                          onClick={() => {
                            setShowUserMenu(false);
                            signOut();
                          }}
                          className="w-full text-left flex items-center gap-2.5 px-4 py-2 text-xs font-semibold text-[#EF4444] hover:bg-red-50"
                        >
                          <span>🚪</span> Log Out
                        </button>
                      </div>
                    </div>
                  )}
                </div>
              ) : (
                <div className="flex items-center gap-2">
                  <Link
                    href="/auth/login"
                    className="px-3 py-1.5 rounded-xl text-xs font-bold text-white hover:bg-white/10 transition-colors"
                  >
                    Sign In
                  </Link>
                  <Link
                    href="/auth/register"
                    className="px-3.5 py-1.5 rounded-xl text-xs font-black bg-[#F0632E] text-white hover:bg-[#D8521F] transition-all"
                  >
                    Join Free
                  </Link>
                </div>
              )}

              {/* Mobile menu hamburger */}
              <button
                onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
                className="lg:hidden p-2 rounded-xl bg-white/10 text-white hover:bg-white/15"
                aria-label="Toggle Navigation"
              >
                {mobileMenuOpen ? '✕' : '☰'}
              </button>
            </div>
          </div>
        </div>

        {/* Mobile Navigation Drawer */}
        {mobileMenuOpen && (
          <div className="lg:hidden bg-[#1A1A3D] border-t border-white/10 px-4 pt-3 pb-5 space-y-3">
            <Link
              href="/location/set"
              onClick={() => setMobileMenuOpen(false)}
              className="w-full flex items-center justify-between px-4 py-2.5 rounded-xl bg-white/10 text-xs font-bold text-white"
            >
              <div className="flex items-center gap-2 min-w-0">
                <span>📍</span>
                <span className="truncate">{locationName}</span>
              </div>
              <span className="text-white/70 text-[10px] flex-shrink-0">Change →</span>
            </Link>

            <form onSubmit={handleSearchSubmit} className="relative">
              <input
                type="text"
                placeholder="Search deals, stores…"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="w-full pl-9 pr-3 py-2 rounded-xl bg-white/10 border border-white/20 text-xs text-white placeholder-white/50 focus:outline-none"
              />
              <span className="absolute left-3 top-2.5 text-xs text-white/60">🔍</span>
            </form>

            <div className="grid grid-cols-2 gap-2 pt-1">
              {navLinks.map((link) => (
                <Link
                  key={link.href}
                  href={link.href}
                  onClick={() => setMobileMenuOpen(false)}
                  className="px-3 py-2 rounded-xl bg-white/5 hover:bg-white/10 text-xs font-bold text-white/90 text-center"
                >
                  {link.label}
                </Link>
              ))}
              <Link
                href="/about"
                onClick={() => setMobileMenuOpen(false)}
                className="px-3 py-2 rounded-xl bg-white/5 hover:bg-white/10 text-xs font-bold text-white/90 text-center"
              >
                ℹ️ About
              </Link>
            </div>
          </div>
        )}
      </header>

      {/* Location Modal */}
      {showLocationModal && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
          <div
            ref={modalRef}
            className="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl space-y-4 text-[#111827]"
          >
            <div className="flex items-center justify-between">
              <div>
                <h3 className="font-black text-lg text-[#111827]">📍 Set Delivery Location</h3>
                <p className="text-xs text-[#6B7280]">
                  Search an area or detect your live GPS position
                </p>
              </div>
              <button
                onClick={() => setShowLocationModal(false)}
                className="w-8 h-8 rounded-full bg-[#F3F4F6] text-gray-500 hover:bg-[#E5E7EB] flex items-center justify-center font-bold"
              >
                ✕
              </button>
            </div>

            <button
              onClick={handleUseCurrentLocation}
              disabled={gpsLoading}
              className="w-full flex items-center justify-center gap-2 py-3.5 px-4 rounded-2xl bg-[#F0632E] hover:bg-[#D8521F] text-white font-black text-xs transition-colors"
            >
              <span>🎯</span>
              {gpsLoading ? 'Locating via GPS…' : 'Use Current Location (Live GPS)'}
            </button>

            {gpsError && <div className="flash-error text-xs">{gpsError}</div>}

            <div className="relative">
              <input
                type="text"
                placeholder="Search for area, street, locality…"
                value={locationSearchInput}
                onChange={(e) => setLocationSearchInput(e.target.value)}
                className="w-full pl-9 pr-3 py-2.5 rounded-xl bg-[#F9FAFB] border border-[#E5E7EB] text-xs text-[#111827] focus:outline-none focus:border-[#F0632E]"
              />
              <span className="absolute left-3 top-3 text-xs text-[#9CA3AF]">🔍</span>
              {locSearchLoading && (
                <span className="absolute right-3 top-3 text-[10px] text-[#F0632E] font-bold">
                  Searching…
                </span>
              )}
            </div>

            {locationSearchResults.length > 0 && (
              <div className="border border-[#E5E7EB] rounded-2xl p-2 bg-[#F9FAFB] space-y-1 max-h-48 overflow-y-auto">
                {locationSearchResults.map((res, i) => (
                  <button
                    key={i}
                    onClick={() => handleSelectCustomLocation(res)}
                    className="w-full text-left p-2 rounded-xl text-xs hover:bg-white transition-colors flex items-start gap-2"
                  >
                    <span>📍</span>
                    <span className="text-[#111827] font-semibold">{res.display}</span>
                  </button>
                ))}
              </div>
            )}

            <div className="flex gap-2 pt-2 border-t border-[#F3F4F6]">
              <Link
                href="/location/set"
                onClick={() => setShowLocationModal(false)}
                className="flex-1 py-2.5 rounded-xl bg-[#F3F4F6] text-center text-xs font-bold text-[#111827] hover:bg-[#E5E7EB]"
              >
                Open Full Location Picker
              </Link>
              <Link
                href="/location/confirm"
                onClick={() => setShowLocationModal(false)}
                className="flex-1 py-2.5 rounded-xl bg-[#12122B] text-center text-xs font-bold text-white hover:opacity-90"
              >
                Adjust Pin on Map 📍
              </Link>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
