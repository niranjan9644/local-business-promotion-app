'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { supabase } from '@/lib/supabase';
import { Business, Promotion } from '@/types/database.types';

export default function HomePage() {
  const router = useRouter();
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCity, setSelectedCity] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('');

  const [businesses, setBusinesses] = useState<Business[]>([]);
  const [promotions, setPromotions] = useState<Promotion[]>([]);
  const [stats, setStats] = useState({ businesses: 0, promotions: 0, users: 0 });
  const [loading, setLoading] = useState(true);

  // Fetch initial data
  const fetchData = async () => {
    setLoading(true);
    try {
      // Fetch featured/active businesses
      const { data: bizData } = await supabase
        .from('businesses')
        .select('*')
        .eq('is_active', true)
        .order('created_at', { ascending: false })
        .limit(6);
      
      if (bizData) setBusinesses(bizData as Business[]);

      // Fetch active promotions
      const { data: promoData } = await supabase
        .from('promotions')
        .select('*')
        .eq('is_active', true)
        .order('created_at', { ascending: false })
        .limit(5);
      
      if (promoData) setPromotions(promoData as Promotion[]);

      // Fetch counters
      const { count: bizCount } = await supabase.from('businesses').select('*', { count: 'exact', head: true });
      const { count: promoCount } = await supabase.from('promotions').select('*', { count: 'exact', head: true });
      const { count: profileCount } = await supabase.from('profiles').select('*', { count: 'exact', head: true });

      setStats({
        businesses: bizCount || 0,
        promotions: promoCount || 0,
        users: profileCount || 0
      });
    } catch (err) {
      console.error('Error fetching homepage data:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();

    // 1. Subscribe to new business additions
    const bizChannel = supabase
      .channel('businesses-live')
      .on('postgres_changes', {
        event: 'INSERT',
        schema: 'public',
        table: 'businesses',
      }, (payload) => {
        const newBiz = payload.new as Business;
        if (newBiz.is_active) {
          setBusinesses(prev => [newBiz, ...prev.slice(0, 5)]);
          setStats(prev => ({ ...prev, businesses: prev.businesses + 1 }));
        }
      })
      .subscribe();

    // 2. Subscribe to new promotions
    const promoChannel = supabase
      .channel('promotions-live')
      .on('postgres_changes', {
        event: 'INSERT',
        schema: 'public',
        table: 'promotions',
      }, (payload) => {
        const newPromo = payload.new as Promotion;
        if (newPromo.is_active) {
          setPromotions(prev => [newPromo, ...prev.slice(0, 4)]);
          setStats(prev => ({ ...prev, promotions: prev.promotions + 1 }));
        }
      })
      .subscribe();

    return () => {
      supabase.removeChannel(bizChannel);
      supabase.removeChannel(promoChannel);
    };
  }, []);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const queryParams = new URLSearchParams();
    if (searchQuery) queryParams.set('q', searchQuery);
    if (selectedCity) queryParams.set('city', selectedCity);
    if (selectedCategory) queryParams.set('category', selectedCategory);
    
    router.push(`/explore?${queryParams.toString()}`);
  };

  return (
    <div className="flex flex-col min-h-screen">
      
      {/* Hero Section */}
      <section className="bg-gradient-to-br from-[#1A1A2E] via-[#162447] to-[#1F4068] text-white py-24 relative overflow-hidden">
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_top_right,rgba(255,107,53,0.15),transparent_50%)]" />
        
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 relative z-10 text-center space-y-8">
          <span className="bg-[#FF6B35]/10 text-[#FF6B35] px-4 py-1.5 rounded-full font-bold text-sm tracking-wider uppercase inline-block border border-[#FF6B35]/20">
            Discover Your Neighborhood
          </span>
          <h1 className="text-4xl sm:text-6xl font-extrabold tracking-tight max-w-4xl mx-auto leading-tight">
            Put Your Local Business <span className="text-[#FF6B35]">on the Map</span>
          </h1>
          <p className="text-lg sm:text-xl text-slate-300 max-w-2xl mx-auto">
            Discover active promotions, support neighborhood stores, and claim exclusive vouchers directly from local merchants near you.
          </p>

          {/* Search Box */}
          <form onSubmit={handleSearch} className="max-w-4xl mx-auto bg-white p-4 rounded-2xl sm:rounded-full shadow-2xl text-slate-800 flex flex-col sm:flex-row gap-3">
            <div className="flex-1 flex items-center gap-2 px-3 border-b sm:border-b-0 sm:border-r border-slate-100 pb-2 sm:pb-0">
              <span className="text-slate-400">🔍</span>
              <input
                type="text"
                placeholder="Search business name or keyword..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="w-full focus:outline-none font-medium text-slate-700 bg-transparent placeholder-slate-400"
              />
            </div>
            
            <div className="w-full sm:w-48 px-3 border-b sm:border-b-0 sm:border-r border-slate-100 pb-2 sm:pb-0">
              <select
                value={selectedCity}
                onChange={(e) => setSelectedCity(e.target.value)}
                className="w-full focus:outline-none font-semibold text-slate-600 bg-transparent cursor-pointer"
              >
                <option value="">All Cities</option>
                <option value="Delhi">Delhi</option>
                <option value="Mumbai">Mumbai</option>
                <option value="Bangalore">Bangalore</option>
                <option value="Pune">Pune</option>
              </select>
            </div>

            <div className="w-full sm:w-48 px-3 pb-2 sm:pb-0">
              <select
                value={selectedCategory}
                onChange={(e) => setSelectedCategory(e.target.value)}
                className="w-full focus:outline-none font-semibold text-slate-600 bg-transparent cursor-pointer"
              >
                <option value="">All Categories</option>
                <option value="Food">Food & Drink</option>
                <option value="Salon">Salon & Beauty</option>
                <option value="Retail">Retail Shops</option>
                <option value="Services">Services</option>
              </select>
            </div>

            <button
              type="submit"
              className="bg-[#FF6B35] hover:bg-[#E8551E] text-white px-8 py-3 rounded-xl sm:rounded-full font-bold shadow-lg shadow-[#FF6B35]/25 transition-all duration-300 hover:scale-102 flex-shrink-0"
            >
              Search
            </button>
          </form>
        </div>
      </section>

      {/* Stats Counter Section */}
      <section className="bg-white py-12 border-b border-slate-100">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-8 text-center">
            
            <div className="space-y-1">
              <div className="text-4xl font-extrabold text-[#1A1A2E]">{stats.businesses}</div>
              <p className="text-slate-500 font-semibold text-sm uppercase tracking-wider">Registered Businesses</p>
            </div>

            <div className="space-y-1 border-y sm:border-y-0 sm:border-x border-slate-100 py-6 sm:py-0">
              <div className="text-4xl font-extrabold text-[#FF6B35]">{stats.promotions}</div>
              <p className="text-slate-500 font-semibold text-sm uppercase tracking-wider">Active Promotions</p>
            </div>

            <div className="space-y-1">
              <div className="text-4xl font-extrabold text-[#1A1A2E]">{stats.users}</div>
              <p className="text-slate-500 font-semibold text-sm uppercase tracking-wider">Community Members</p>
            </div>

          </div>
        </div>
      </section>

      {/* Live Promotions Carousel/List */}
      <section className="py-20 bg-slate-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 space-y-10">
          <div className="flex justify-between items-end">
            <div>
              <span className="text-sm font-bold text-[#FF6B35] tracking-widest uppercase">Special Offers</span>
              <h2 className="text-3xl font-extrabold text-[#1A1A2E] mt-1">Live Active Deals</h2>
            </div>
            <Link href="/explore" className="text-[#FF6B35] font-bold hover:underline">View All Deals &rarr;</Link>
          </div>

          {loading ? (
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-6">
              {[1, 2, 3].map(i => (
                <div key={i} className="bg-slate-200 animate-pulse h-48 rounded-2xl" />
              ))}
            </div>
          ) : promotions.length === 0 ? (
            <div className="bg-white p-12 rounded-2xl text-center border border-slate-150 text-slate-500 font-semibold">
              No promotions active right now. Check back soon!
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
              {promotions.map((promo) => (
                <div key={promo.id} className="bg-white rounded-2xl border border-slate-100 shadow-sm hover:shadow-md transition-shadow overflow-hidden flex flex-col justify-between">
                  <div className="p-6 space-y-4">
                    <div className="flex justify-between items-start gap-4">
                      <span className="px-3 py-1 bg-amber-50 text-[#FF6B35] border border-[#FF6B35]/10 rounded-lg text-xs font-bold uppercase">
                        {promo.discount_percent}% OFF
                      </span>
                      <span className="text-slate-400 text-xs font-semibold">Code: {promo.promo_code || 'N/A'}</span>
                    </div>
                    <div>
                      <h3 className="font-bold text-lg text-slate-800 line-clamp-1">{promo.title}</h3>
                      <p className="text-sm text-slate-500 line-clamp-2 mt-1">{promo.description}</p>
                    </div>
                  </div>
                  <div className="px-6 py-4 bg-slate-50 border-t border-slate-100 flex justify-between items-center text-xs font-bold">
                    <span className="text-slate-400">Ends: {promo.end_date || 'Ongoing'}</span>
                    <Link href={`/business/${promo.business_id}`} className="text-[#FF6B35] hover:underline">
                      Claim Deal &rarr;
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Featured Businesses Section */}
      <section className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 space-y-10">
          <div className="flex justify-between items-end">
            <div>
              <span className="text-sm font-bold text-[#FF6B35] tracking-widest uppercase">Verified Partners</span>
              <h2 className="text-3xl font-extrabold text-[#1A1A2E] mt-1">Featured Local Businesses</h2>
            </div>
            <Link href="/explore" className="text-[#FF6B35] font-bold hover:underline">Explore More &rarr;</Link>
          </div>

          {loading ? (
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-6">
              {[1, 2, 3].map(i => (
                <div key={i} className="bg-slate-200 animate-pulse h-64 rounded-2xl" />
              ))}
            </div>
          ) : businesses.length === 0 ? (
            <div className="bg-slate-50 p-12 rounded-2xl text-center text-slate-500 font-semibold">
              No registered businesses found. Be the first to add your store!
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
              {businesses.map((biz) => (
                <Link key={biz.id} href={`/business/${biz.id}`} className="group bg-slate-50/50 hover:bg-white rounded-2xl border border-slate-100 hover:border-slate-200 p-6 flex flex-col justify-between hover:shadow-xl hover:-translate-y-1 transition-all duration-300">
                  <div className="space-y-4">
                    <div className="flex justify-between items-start">
                      <div className="w-12 h-12 bg-white rounded-xl shadow-inner border border-slate-100 flex items-center justify-center font-bold text-slate-500 text-lg overflow-hidden">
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

                  <div className="flex items-center justify-between text-xs font-bold text-slate-400 mt-6 pt-4 border-t border-slate-100">
                    <span>📍 {biz.city || 'Local'}</span>
                    <span className="px-2.5 py-1 bg-slate-100 text-slate-600 rounded-lg">{biz.category}</span>
                  </div>
                </Link>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Info Call to Action Banner */}
      <section className="bg-slate-900 text-white py-16 text-center">
        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 space-y-6">
          <h2 className="text-3xl sm:text-4xl font-extrabold">Are you a Business Owner?</h2>
          <p className="text-slate-400 max-w-xl mx-auto">
            Promote your services, create discounts, track profile reviews, and grow your local customer base with ease.
          </p>
          <div className="flex justify-center gap-4">
            <Link href="/signup?role=business_owner" className="px-6 py-3 bg-[#FF6B35] hover:bg-[#E8551E] text-white font-bold rounded-xl shadow-lg transition-colors">
              List Your Business Free
            </Link>
          </div>
        </div>
      </section>
      
    </div>
  );
}
