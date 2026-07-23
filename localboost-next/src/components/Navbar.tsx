'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useAuth } from '@/context/AuthContext';
import { useRouter } from 'next/navigation';
import { useToast } from './Providers';

export default function Navbar() {
  const { user, profile, role, signOut } = useAuth();
  const [isOpen, setIsOpen] = useState(false);
  const router = useRouter();
  const { showToast } = useToast();

  const handleLogout = async () => {
    try {
      await signOut();
      showToast('Logged out successfully', 'info');
      router.push('/');
    } catch (err) {
      console.error(err);
      showToast('Logout failed', 'error');
    }
  };

  return (
    <nav className="fixed top-0 left-0 w-full bg-white/95 backdrop-blur-md border-b border-slate-100 z-50 transition-all duration-300">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-20">
          
          {/* Logo */}
          <Link href="/" className="flex items-center gap-2.5 group">
            <div className="w-10 h-10 bg-[#FF6B35] rounded-xl flex items-center justify-center text-white font-extrabold text-xl shadow-md shadow-[#FF6B35]/25 transition-transform group-hover:scale-105">
              L
            </div>
            <span className="font-sans font-extrabold text-2xl text-[#1A1A2E] tracking-tight">
              Local<span className="text-[#FF6B35]">Boost</span>
            </span>
          </Link>

          {/* Desktop Nav Items */}
          <div className="hidden md:flex items-center gap-8">
            <Link href="/" className="font-semibold text-slate-600 hover:text-[#FF6B35] transition-colors">
              Home
            </Link>
            <Link href="/explore" className="font-semibold text-slate-600 hover:text-[#FF6B35] transition-colors">
              Explore
            </Link>

            {/* Role specific links */}
            {user && (
              <>
                {role === 'business_owner' && (
                  <>
                    <Link href="/dashboard" className="font-semibold text-[#1A1A2E] hover:text-[#FF6B35] transition-colors">
                      Owner Dashboard
                    </Link>
                    <Link href="/dashboard/business" className="font-semibold text-slate-600 hover:text-[#FF6B35] transition-colors">
                      My Business
                    </Link>
                  </>
                )}
                {role === 'customer' && (
                  <>
                    <Link href="/profile" className="font-semibold text-slate-600 hover:text-[#FF6B35] transition-colors">
                      My Profile
                    </Link>
                  </>
                )}
                {role === 'admin' && (
                  <Link href="/admin" className="font-semibold text-rose-600 hover:text-[#FF6B35] transition-colors">
                    Admin
                  </Link>
                )}
              </>
            )}
          </div>

          {/* User actions */}
          <div className="hidden md:flex items-center gap-4">
            {user ? (
              <div className="flex items-center gap-4">
                <div className="flex items-center gap-2.5">
                  <div className="w-9 h-9 bg-slate-100 rounded-full flex items-center justify-center font-bold text-[#1A1A2E] border border-slate-200">
                    {profile?.full_name ? profile.full_name.substring(0, 2).toUpperCase() : 'U'}
                  </div>
                  <span className="text-sm font-semibold text-slate-700">
                    {profile?.full_name || user.email}
                  </span>
                </div>
                <button
                  onClick={handleLogout}
                  className="px-4 py-2 border border-slate-200 text-slate-700 hover:bg-slate-50 font-semibold rounded-xl transition-all"
                >
                  Logout
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-3">
                <Link
                  href="/login"
                  className="px-5 py-2.5 text-slate-700 hover:bg-slate-50 font-semibold rounded-xl transition-all"
                >
                  Login
                </Link>
                <Link
                  href="/signup"
                  className="px-5 py-2.5 bg-[#FF6B35] hover:bg-[#E8551E] text-white font-semibold rounded-xl shadow-lg shadow-[#FF6B35]/20 transition-all hover:-translate-y-0.5"
                >
                  Join LocalBoost
                </Link>
              </div>
            )}
          </div>

          {/* Hamburger button (Mobile) */}
          <div className="md:hidden">
            <button
              onClick={() => setIsOpen(!isOpen)}
              className="text-slate-800 p-2 focus:outline-none"
            >
              <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                {isOpen ? (
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
                ) : (
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M4 6h16M4 12h16M4 18h16" />
                )}
              </svg>
            </button>
          </div>

        </div>
      </div>

      {/* Mobile Menu Drawer */}
      {isOpen && (
        <div className="md:hidden bg-white border-t border-slate-100 px-4 pt-4 pb-6 space-y-3 shadow-lg">
          <Link
            href="/"
            onClick={() => setIsOpen(false)}
            className="block px-3 py-2 rounded-xl text-base font-semibold text-slate-700 hover:bg-slate-50"
          >
            Home
          </Link>
          <Link
            href="/explore"
            onClick={() => setIsOpen(false)}
            className="block px-3 py-2 rounded-xl text-base font-semibold text-slate-700 hover:bg-slate-50"
          >
            Explore
          </Link>

          {user && (
            <>
              {role === 'business_owner' && (
                <>
                  <Link
                    href="/dashboard"
                    onClick={() => setIsOpen(false)}
                    className="block px-3 py-2 rounded-xl text-base font-semibold text-slate-700 hover:bg-slate-50"
                  >
                    Dashboard
                  </Link>
                  <Link
                    href="/dashboard/business"
                    onClick={() => setIsOpen(false)}
                    className="block px-3 py-2 rounded-xl text-base font-semibold text-slate-700 hover:bg-slate-50"
                  >
                    My Business
                  </Link>
                </>
              )}
              {role === 'customer' && (
                <Link
                  href="/profile"
                  onClick={() => setIsOpen(false)}
                  className="block px-3 py-2 rounded-xl text-base font-semibold text-slate-700 hover:bg-slate-50"
                >
                  My Profile
                </Link>
              )}
              {role === 'admin' && (
                <Link
                  href="/admin"
                  onClick={() => setIsOpen(false)}
                  className="block px-3 py-2 rounded-xl text-base font-semibold text-rose-600 hover:bg-slate-50"
                >
                  Admin
                </Link>
              )}
            </>
          )}

          <hr className="border-slate-100 my-2" />

          {user ? (
            <div className="space-y-3">
              <div className="px-3 py-1 text-sm text-slate-500 font-semibold">
                Signed in as: <span className="text-slate-800">{profile?.full_name || user.email}</span>
              </div>
              <button
                onClick={() => {
                  setIsOpen(false);
                  handleLogout();
                }}
                className="w-full text-center px-4 py-2.5 border border-slate-200 text-slate-700 hover:bg-slate-50 font-semibold rounded-xl transition-all"
              >
                Logout
              </button>
            </div>
          ) : (
            <div className="grid grid-cols-2 gap-3">
              <Link
                href="/login"
                onClick={() => setIsOpen(false)}
                className="w-full text-center py-2.5 border border-slate-200 text-slate-700 font-semibold rounded-xl"
              >
                Login
              </Link>
              <Link
                href="/signup"
                onClick={() => setIsOpen(false)}
                className="w-full text-center py-2.5 bg-[#FF6B35] text-white font-semibold rounded-xl"
              >
                Sign Up
              </Link>
            </div>
          )}
        </div>
      )}
    </nav>
  );
}
