// src/app/api/businesses/route.ts
import fs from 'fs';
import os from 'os';
import path from 'path';
import { NextRequest, NextResponse } from 'next/server';
import { distanceBetween } from 'geofire-common';
import { GeoPoint, getAdminDb } from '@/lib/firebaseAdmin';

export const dynamic = 'force-dynamic';

interface CachedDoc {
  id: string;
  data: Record<string, any>;
  lat: number;
  lng: number;
}

const memoryCache = new Map<string, { ts: number; docs: CachedDoc[] }>();
let merchantCache: { ts: number; docs: CachedDoc[] } | null = null;
const CACHE_TTL_MS = 6 * 60 * 60 * 1000; // 6 hours for heavy OSM geo snapshot
const MERCHANT_CACHE_TTL_MS = 15 * 1000; // 15 seconds so newly created/updated merchant stores appear immediately for customers
const DISK_CACHE_DIR = path.join(os.tmpdir(), 'localboost-cache');

function readDiskCache(key: string): { ts: number; docs: CachedDoc[] } | null {
  try {
    const file = path.join(DISK_CACHE_DIR, `${key.replace(/[^a-zA-Z0-9._-]/g, '_')}.json`);
    if (!fs.existsSync(file)) return null;
    return JSON.parse(fs.readFileSync(file, 'utf-8'));
  } catch (_) {
    return null;
  }
}

function writeDiskCache(key: string, entry: { ts: number; docs: CachedDoc[] }) {
  try {
    fs.mkdirSync(DISK_CACHE_DIR, { recursive: true });
    const file = path.join(DISK_CACHE_DIR, `${key.replace(/[^a-zA-Z0-9._-]/g, '_')}.json`);
    fs.writeFileSync(file, JSON.stringify(entry));
  } catch (_) {}
}

function extractLatLng(d: Record<string, any>): { lat: number; lng: number } | null {
  const lat = d.lat ?? d.latitude ?? d.geoPoint?.latitude ?? d.geoPoint?._latitude;
  const lng = d.lng ?? d.longitude ?? d.geoPoint?.longitude ?? d.geoPoint?._longitude;
  if (
    typeof lat === 'number' &&
    typeof lng === 'number' &&
    !Number.isNaN(lat) &&
    !Number.isNaN(lng) &&
    (lat !== 0 || lng !== 0)
  ) {
    return { lat, lng };
  }
  return null;
}

function serializeDoc(d: Record<string, any>, lat: number, lng: number): Record<string, any> {
  const out: Record<string, any> = {};
  for (const [k, v] of Object.entries(d)) {
    if (v && typeof v === 'object' && typeof (v as any).toMillis === 'function') {
      out[k] = (v as any).toMillis();
    } else if (k === 'geoPoint') {
      out[k] = { latitude: lat, longitude: lng };
    } else {
      out[k] = v;
    }
  }
  out.lat = lat;
  out.lng = lng;
  return out;
}

export async function GET(req: NextRequest) {
  const db = getAdminDb();
  if (!db) {
    return NextResponse.json({ error: 'Firebase Admin not configured' }, { status: 500 });
  }

  const { searchParams } = new URL(req.url);
  const lat = parseFloat(searchParams.get('lat') || '13.0827');
  const lng = parseFloat(searchParams.get('lng') || '80.2707');
  const radiusParam = searchParams.get('radiusKm');
  const radiusKm =
    radiusParam === 'all' || radiusParam === '0'
      ? 100
      : Math.min(200, Math.max(1, parseFloat(radiusParam || '60')));

  // Use a quantized 0.5° regional envelope (~70+ km) so radius slider switches and nearby
  // coordinate changes all reuse ONE consolidated Firestore snapshot instead of re-reading 3,500+ docs.
  const regionLat = Math.round(lat * 2) / 2;
  const regionLng = Math.round(lng * 2) / 2;
  const latDelta = Math.max(0.65, radiusKm / 111.0);
  const lngDelta = Math.max(
    0.65,
    radiusKm / (111.0 * Math.max(0.2, Math.cos((regionLat * Math.PI) / 180)))
  );

  const south = Math.round((regionLat - latDelta) * 10) / 10;
  const north = Math.round((regionLat + latDelta) * 10) / 10;
  const west = Math.round((regionLng - lngDelta) * 10) / 10;
  const east = Math.round((regionLng + lngDelta) * 10) / 10;
  const cacheKey = `biz_region_${south}_${west}_${north}_${east}`;

  const forceRefresh = searchParams.get('refresh') === '1';
  let geoDocs: CachedDoc[] | null = null;
  if (!forceRefresh) {
    const mem = memoryCache.get(cacheKey);
    if (mem && Date.now() - mem.ts < CACHE_TTL_MS) {
      geoDocs = mem.docs;
    } else {
      const disk = readDiskCache(cacheKey);
      if (disk && Date.now() - disk.ts < CACHE_TTL_MS) {
        geoDocs = disk.docs;
        memoryCache.set(cacheKey, disk);
      }
    }
  }

  let liveMerchantDocs: CachedDoc[] | null =
    !forceRefresh && merchantCache && Date.now() - merchantCache.ts < MERCHANT_CACHE_TTL_MS
      ? merchantCache.docs
      : null;

  if (!liveMerchantDocs) {
    try {
      const [merchantSnap, ownerRoleSnap] = await Promise.all([
        db.collection('businesses').where('claimed', '==', true).limit(200).get(),
        db.collection('businesses').where('role', '==', 'business').limit(200).get(),
      ]);
      const mMap = new Map<string, CachedDoc>();
      for (const docSnap of [...merchantSnap.docs, ...ownerRoleSnap.docs]) {
        if (mMap.has(docSnap.id)) continue;
        const d = docSnap.data();
        const coords = extractLatLng(d) || { lat: 13.0827, lng: 80.2707 };
        mMap.set(docSnap.id, {
          id: docSnap.id,
          data: serializeDoc(d, coords.lat, coords.lng),
          lat: coords.lat,
          lng: coords.lng,
        });
      }
      liveMerchantDocs = Array.from(mMap.values());
      merchantCache = { ts: Date.now(), docs: liveMerchantDocs };
    } catch (_) {
      liveMerchantDocs = merchantCache?.docs || [];
    }
  }

  if (!geoDocs) {
    try {
      const geoSnap = await db
        .collection('businesses')
        .where('geoPoint', '>=', new GeoPoint(south, west))
        .where('geoPoint', '<=', new GeoPoint(north, east))
        .limit(4000)
        .get();

      const docMap = new Map<string, CachedDoc>();
      for (const docSnap of geoSnap.docs) {
        const d = docSnap.data();
        const coords = extractLatLng(d);
        if (!coords) continue;
        if (coords.lng < west || coords.lng > east) continue;
        docMap.set(docSnap.id, {
          id: docSnap.id,
          data: serializeDoc(d, coords.lat, coords.lng),
          lat: coords.lat,
          lng: coords.lng,
        });
      }

      geoDocs = Array.from(docMap.values());
      const entry = { ts: Date.now(), docs: geoDocs };
      memoryCache.set(cacheKey, entry);
      writeDiskCache(cacheKey, entry);
    } catch (err: any) {
      console.warn('[API /businesses] Firestore query error:', err?.message || err);
      const stale = memoryCache.get(cacheKey) || readDiskCache(cacheKey);
      if (stale) {
        geoDocs = stale.docs;
      } else if (liveMerchantDocs.length > 0) {
        geoDocs = [];
      } else {
        return NextResponse.json(
          {
            total: 0,
            center: { lat, lng },
            radiusKm,
            businesses: [],
            quotaExceeded: String(err?.message || '').includes('RESOURCE_EXHAUSTED'),
            error: String(err?.message || 'Firestore query failed'),
          },
          { status: 200 }
        );
      }
    }
  }

  const mergedMap = new Map<string, CachedDoc>();
  for (const m of liveMerchantDocs) mergedMap.set(m.id, m);
  for (const g of geoDocs) {
    if (!mergedMap.has(g.id)) mergedMap.set(g.id, g);
  }
  const rawDocs = Array.from(mergedMap.values());

  const results = rawDocs
    .map((item) => {
      const distanceKm = distanceBetween([item.lat, item.lng], [lat, lng]);
      return {
        id: item.id,
        data: item.data,
        distanceKm,
      };
    })
    .filter((item) => radiusParam === 'all' || item.distanceKm <= radiusKm)
    .sort((a, b) => a.distanceKm - b.distanceKm);

  return NextResponse.json({
    total: results.length,
    center: { lat, lng },
    radiusKm,
    businesses: results,
  });
}
