'use client';

import React, { useEffect, useState, Suspense } from 'react';
import { useSearchParams } from 'next/navigation';
import { supabase } from '@/lib/supabase';
import { Business } from '@/types/database.types';
import Link from 'next/link';

function ExploreContent() {
  const searchParams = useSearchParams();
  
  const [businesses, setBusinesses] = useState<Business[]>([]);
  const [loading, setLoading] = useState(true);
  
  // Search & Filter state
  const [query, setQuery] = useState(searchParams.get('q') || '');
  const [city, setCity] = useState(searchParams.get('city') || '');
  const [category, setCategory] = useState(searchParams.get('category') || '');
  const [minRating, setMinRating] = useState('0');

  const fetchFilteredBusinesses = async () => {
    setLoading(true);
    try {
      let q = supabase
        .from('businesses')
        .select('*')
        .eq('is_active', true);
      
      if (query) {
        q = q.ilike('name', `%${query}%`);
      }
      
      if (city) {
        q = q.eq('city', city);
      }
      
      if (category) {
        q = q.eq('category', category);
      }

      if (minRating && minRating !== '0') {
        q = q.gte('rating', parseFloat(minRating));
      }

      const { data, error } = await q.order('rating', { ascending: false });
      
      if (error) {
        console.error(error.message);
      } else if (data) {
        setBusinesses(data as Business[]);
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchFilteredBusinesses();
  }, [query, city, category, minRating]);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      
      <div>
        <h1 className="text-3xl sm:text-4xl font-extrabold text-[#1A1A2E]">Explore Local Directory</h1>
        <p className="text-slate-500 font-medium">Find and filter top businesses in your community.</p>
      </div>

      {/* Filter Control Bar */}
      <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm flex flex-col md:flex-row gap-4">
        
        {/* Search */}
        <div className="flex-1 flex items-center gap-2 px-3 py-2 border border-slate-200 rounded-xl bg-slate-50">
          <span className="text-slate-400">🔍</span>
          <input
            type="text"
            placeholder="Search business names..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            className="w-full bg-transparent focus:outline-none font-semibold text-slate-700 text-sm"
          />
        </div>

        {/* City Filter */}
        <div className="w-full md:w-48">
          <select
            value={city}
            onChange={(e) => setCity(e.target.value)}
            className="w-full border border-slate-200 rounded-xl px-3 py-2.5 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
          >
            <option value="">All Cities</option>
            <option value="Delhi">Delhi</option>
            <option value="Mumbai">Mumbai</option>
            <option value="Bangalore">Bangalore</option>
            <option value="Pune">Pune</option>
          </select>
        </div>

        {/* Category Filter */}
        <div className="w-full md:w-48">
          <select
            value={category}
            onChange={(e) => setCategory(e.target.value)}
            className="w-full border border-slate-200 rounded-xl px-3 py-2.5 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
          >
            <option value="">All Categories</option>
            <option value="Food">Food & Drink</option>
            <option value="Salon">Salon & Beauty</option>
            <option value="Retail">Retail Shops</option>
            <option value="Services">Services</option>
          </select>
        </div>

        {/* Rating Filter */}
        <div className="w-full md:w-48">
          <select
            value={minRating}
            onChange={(e) => setMinRating(e.target.value)}
            className="w-full border border-slate-200 rounded-xl px-3 py-2.5 bg-slate-50 font-semibold text-slate-700 text-sm focus:outline-none focus:ring-1 focus:ring-[#FF6B35]"
          >
            <option value="0">All Ratings</option>
            <option value="4.5">★ 4.5 & Above</option>
            <option value="4.0">★ 4.0 & Above</option>
            <option value="3.0">★ 3.0 & Above</option>
          </select>
        </div>

      </div>

      {/* Businesses Grid */}
      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          {[1, 2, 3, 4, 5, 6].map(i => (
            <div key={i} className="bg-white border border-slate-100 p-6 rounded-2xl h-64 animate-pulse space-y-4">
              <div className="w-12 h-12 bg-slate-200 rounded-xl" />
              <div className="h-6 bg-slate-200 rounded-md w-3/4" />
              <div className="h-4 bg-slate-200 rounded-md w-1/2" />
            </div>
          ))}
        </div>
      ) : businesses.length === 0 ? (
        <div className="bg-white border border-slate-100 p-16 rounded-2xl text-center text-slate-500 font-semibold shadow-sm">
          No businesses found matching your criteria. Try adjusting your query or filters.
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
          {businesses.map((biz) => (
            <Link key={biz.id} href={`/business/${biz.id}`} className="group bg-white rounded-2xl border border-slate-100 hover:border-slate-200 p-6 flex flex-col justify-between hover:shadow-xl hover:-translate-y-0.5 transition-all duration-300">
              <div className="space-y-4">
                
                {/* Logo and verified */}
                <div className="flex justify-between items-start">
                  <div className="w-12 h-12 bg-slate-50 rounded-xl shadow-inner border border-slate-100 flex items-center justify-center font-bold text-slate-500 text-lg overflow-hidden">
                    {biz.logo_url ? (
                      <img src={biz.logo_url} alt={biz.name} className="w-full h-full object-cover" />
                    ) : (
                      biz.name.substring(0, 2).toUpperCase()
                    )}
                  </div>
                  
                  {biz.is_verified && (
                    <span className="px-2 py-0.5 bg-emerald-50 text-emerald-600 border border-emerald-200 rounded-md text-[10px] font-bold uppercase tracking-wider">
                      ✓ Verified
                    </span>
                  )}
                </div>

                {/* Body */}
                <div>
                  <h3 className="font-extrabold text-xl text-slate-800 group-hover:text-[#FF6B35] transition-colors">{biz.name}</h3>
                  <div className="flex items-center gap-1.5 mt-1.5">
                    <span className="text-amber-500 text-sm">★</span>
                    <span className="font-bold text-sm text-slate-700">{biz.rating}</span>
                    <span className="text-slate-400 text-xs font-semibold">({biz.total_reviews} reviews)</span>
                  </div>
                  <p className="text-sm text-slate-500 line-clamp-2 mt-2">{biz.description}</p>
                </div>

              </div>

              {/* Bottom details */}
              <div className="flex items-center justify-between text-xs font-bold text-slate-400 mt-6 pt-4 border-t border-slate-100">
                <span>📍 {biz.city || 'Local'}</span>
                <span className="px-2.5 py-1 bg-slate-100 text-slate-600 rounded-lg">{biz.category}</span>
              </div>
            </Link>
          ))}
        </div>
      )}

    </div>
  );
}

export default function ExplorePage() {
  return (
    <Suspense fallback={<div className="text-center py-20 font-bold text-slate-500">Loading Explore...</div>}>
      <ExploreContent />
    </Suspense>
  );
}
