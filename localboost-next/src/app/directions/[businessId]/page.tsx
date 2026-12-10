'use client';

import React, { useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import dynamic from 'next/dynamic';
import { doc, getDoc, addDoc, collection, serverTimestamp } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import { getRoute, extractCoords, RouteStep } from '@/lib/geo';

const LeafletRouteMap = dynamic(() => import('@/components/LeafletRouteMap'), { ssr: false });

interface Business {
  name: string;
  lat: number;
  lng: number;
  address: string;
  category: string;
}

function formatDuration(seconds: number) {
  const mins = Math.max(1, Math.round(seconds / 60));
  if (mins < 60) return `${mins} min`;
  return `${Math.floor(mins / 60)}h ${mins % 60}m`;
}

function formatDistance(meters: number) {
  return meters < 1000 ? `${Math.round(meters)} m` : `${(meters / 1000).toFixed(2)} km`;
}

export default function DirectionsPage() {
  const { businessId } = useParams<{ businessId: string }>();
  const router = useRouter();
  const { user } = useAuth();

  const [business, setBusiness] = useState<Business | null>(null);
  const [userCoords, setUserCoords] = useState<{ lat: number; lng: number } | null>(null);
  const [route, setRoute] = useState<{
    distanceM: number;
    durationS: number;
    geojson: GeoJSON.Geometry;
    steps: RouteStep[];
  } | null>(null);
  const [mode, setMode] = useState<'walking' | 'driving'>('walking');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const applyBusiness = (d: any) => {
      const coords = extractCoords(d);
      if (!coords) {
        setError('This business does not have map coordinates set.');
        setLoading(false);
        return;
      }
      setBusiness({
        name: d.name || 'Local Store',
        lat: coords.lat,
        lng: coords.lng,
        address: d.address ?? d.locality ?? '',
        category: d.category ?? '',
      });
    };

    const loadBiz = async () => {
      try {
        if (user) {
          const snap = await getDoc(doc(db, 'businesses', businessId));
          if (!snap.exists()) {
            setError('Business not found.');
            setLoading(false);
            return;
          }
          applyBusiness(snap.data());
          addDoc(collection(db, 'analytics_events'), {
            businessId,
            type: 'click_directions',
            userId: user.uid,
            createdAt: serverTimestamp(),
          }).catch(() => {});
          return;
        }

        const res = await fetch(`/api/businesses/${encodeURIComponent(businessId)}`);
        if (!res.ok) {
          setError('Business not found.');
          setLoading(false);
          return;
        }
        const payload = await res.json();
        if (!payload.business) {
          setError('Business not found.');
          setLoading(false);
          return;
        }
        applyBusiness(payload.business);
      } catch (_) {
        setError('Could not load business details.');
        setLoading(false);
      }
    };

    loadBiz();
  }, [businessId, user]);

  useEffect(() => {
    const saved = localStorage.getItem('lb_location');
    if (saved) {
      try {
        const p = JSON.parse(saved);
        if (typeof p.lat === 'number' && typeof p.lng === 'number') {
          setUserCoords({ lat: p.lat, lng: p.lng });
        }
      } catch (_) {}
    }
    if ('geolocation' in navigator) {
      navigator.geolocation.getCurrentPosition(
        (pos) => setUserCoords({ lat: pos.coords.latitude, lng: pos.coords.longitude }),
        () => {
          setUserCoords((prev) => prev || { lat: 13.0827, lng: 80.2707 });
        },
        { enableHighAccuracy: true, timeout: 10000 }
      );
    } else {
      setUserCoords((prev) => prev || { lat: 13.0827, lng: 80.2707 });
    }
  }, []);

  useEffect(() => {
    if (!userCoords || !business) return;
    setLoading(true);
    getRoute(userCoords.lat, userCoords.lng, business.lat, business.lng, mode).then((r) => {
      setRoute(r);
      setLoading(false);
    });
  }, [userCoords, business, mode]);

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col">
      <div className="top-back-bar">
        <button
          onClick={() => router.back()}
          className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
        >
          ←
        </button>
        <div className="flex-1 min-w-0">
          <h1 className="text-white font-black text-[16px] truncate">
            {business ? `Directions to ${business.name}` : 'GPS Navigation'}
          </h1>
          {business?.address && (
            <p className="text-white/60 text-[11px] truncate">{business.address}</p>
          )}
        </div>
      </div>

      <div className="max-w-3xl mx-auto w-full flex-1 flex flex-col">
        {/* Mode toggle */}
        <div className="flex gap-2 px-4 py-3 bg-white border-b border-[#E5E7EB]">
          {(['walking', 'driving'] as const).map((m) => (
            <button
              key={m}
              onClick={() => setMode(m)}
              className={`cat-pill ${mode === m ? 'active' : ''}`}
            >
              {m === 'walking' ? '🚶 Walking' : '🚗 Driving'}
            </button>
          ))}
        </div>

        {error && <div className="flash-error m-4">{error}</div>}

        {/* Route summary */}
        {route && business && (
          <div className="app-card mx-4 my-3 space-y-3">
            <div>
              <p className="font-black text-[16px] text-[#111827]">{business.name}</p>
              {business.address && (
                <p className="text-[12px] text-[#6B7280] mt-0.5">{business.address}</p>
              )}
            </div>
            <div className="flex gap-6 bg-[#FBF7F0] p-3 rounded-xl">
              <div>
                <p className="text-[10px] text-[#6B7280] font-bold uppercase">Distance</p>
                <p className="font-black text-[18px] text-[#F0632E]">
                  {formatDistance(route.distanceM)}
                </p>
              </div>
              <div>
                <p className="text-[10px] text-[#6B7280] font-bold uppercase">
                  ETA ({mode})
                </p>
                <p className="font-black text-[18px] text-[#111827]">
                  ⏱️ {formatDuration(route.durationS)}
                </p>
              </div>
            </div>
            <button
              onClick={() =>
                window.open(
                  `https://www.google.com/maps/dir/?api=1&destination=${business.lat},${business.lng}&travelmode=${mode}`,
                  '_blank',
                  'noopener,noreferrer'
                )
              }
              className="btn-primary"
            >
              Open in Google Maps 🗺️
            </button>
          </div>
        )}

        {/* Map */}
        <div style={{ height: 320 }} className="mx-4 mb-3 rounded-2xl overflow-hidden border border-[#E5E7EB]">
          {userCoords && business ? (
            <LeafletRouteMap
              from={userCoords}
              to={{ lat: business.lat, lng: business.lng }}
              routeGeoJSON={route?.geojson ?? null}
            />
          ) : !error ? (
            <div className="skeleton w-full h-full" />
          ) : null}
        </div>

        {/* Turn-by-turn steps */}
        {route && route.steps.length > 0 && (
          <div className="px-4 pb-8">
            <p className="text-[11px] font-black text-[#6B7280] uppercase tracking-widest mb-2">
              Turn-by-Turn Directions
            </p>
            <div className="space-y-2">
              {route.steps.map((step, i) => (
                <div key={i} className="app-card flex gap-3 items-start">
                  <div className="w-6 h-6 rounded-full bg-[#F0632E] text-white text-[10px] font-black flex items-center justify-center flex-shrink-0">
                    {i + 1}
                  </div>
                  <div className="flex-1">
                    <p className="text-[13px] font-semibold text-[#111827]">{step.instruction}</p>
                    <p className="text-[11px] text-[#6B7280]">{formatDistance(step.distanceM)}</p>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {loading && !route && !error && (
          <div className="px-4 text-center py-4 text-[13px] text-[#6B7280]">
            Calculating OSRM route…
          </div>
        )}
      </div>
    </div>
  );
}
