// src/app/api/offers/route.ts
import fs from 'fs';
import os from 'os';
import path from 'path';
import { NextResponse } from 'next/server';
import { getAdminDb } from '@/lib/firebaseAdmin';

export const dynamic = 'force-dynamic';

let memCache: { ts: number; offers: any[] } | null = null;
const CACHE_TTL_MS = 60 * 60 * 1000;
const DISK_CACHE_FILE = path.join(os.tmpdir(), 'localboost-cache', 'offers.json');

function serializeOffer(id: string, d: Record<string, any>) {
  const out: Record<string, any> = { id };
  for (const [k, v] of Object.entries(d)) {
    if (v && typeof v === 'object' && typeof (v as any).toMillis === 'function') {
      out[k] = (v as any).toMillis();
    } else {
      out[k] = v;
    }
  }
  return out;
}

export async function GET() {
  const db = getAdminDb();
  if (!db) {
    return NextResponse.json({ error: 'Firebase Admin not configured' }, { status: 500 });
  }

  if (memCache && Date.now() - memCache.ts < CACHE_TTL_MS) {
    return NextResponse.json({ offers: memCache.offers });
  }

  try {
    const snap = await db.collection('offers').limit(100).get();
    const offers = snap.docs.map((d) => serializeOffer(d.id, d.data()));
    memCache = { ts: Date.now(), offers };
    try {
      fs.mkdirSync(path.dirname(DISK_CACHE_FILE), { recursive: true });
      fs.writeFileSync(DISK_CACHE_FILE, JSON.stringify(memCache));
    } catch (_) {}
    return NextResponse.json({ offers });
  } catch (err: any) {
    console.warn('[API /offers] Firestore error:', err?.message || err);
    if (memCache) return NextResponse.json({ offers: memCache.offers });
    try {
      if (fs.existsSync(DISK_CACHE_FILE)) {
        const parsed = JSON.parse(fs.readFileSync(DISK_CACHE_FILE, 'utf-8'));
        return NextResponse.json({ offers: parsed.offers || [] });
      }
    } catch (_) {}
    return NextResponse.json({
      offers: [],
      quotaExceeded: String(err?.message || '').includes('RESOURCE_EXHAUSTED'),
    });
  }
}
