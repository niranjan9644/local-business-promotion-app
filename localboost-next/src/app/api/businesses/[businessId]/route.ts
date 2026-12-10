// src/app/api/businesses/[businessId]/route.ts
import { NextRequest, NextResponse } from 'next/server';
import { getAdminDb } from '@/lib/firebaseAdmin';

export const dynamic = 'force-dynamic';

function serializeObject(d: Record<string, any>): Record<string, any> {
  const out: Record<string, any> = {};
  for (const [k, v] of Object.entries(d)) {
    if (v && typeof v === 'object' && typeof (v as any).toMillis === 'function') {
      out[k] = (v as any).toMillis();
    } else if (v && typeof v === 'object' && 'latitude' in v && 'longitude' in v) {
      out[k] = { latitude: (v as any).latitude, longitude: (v as any).longitude };
    } else {
      out[k] = v;
    }
  }
  return out;
}

export async function GET(
  _req: NextRequest,
  { params }: { params: { businessId: string } }
) {
  const db = getAdminDb();
  if (!db) {
    return NextResponse.json({ error: 'Firebase Admin not configured' }, { status: 500 });
  }

  const { businessId } = params;
  try {
    const [bizSnap, reviewSnap, offerSnap, invSnap] = await Promise.all([
      db.collection('businesses').doc(businessId).get(),
      db.collection('reviews').where('businessId', '==', businessId).get(),
      db.collection('offers').where('businessId', '==', businessId).get(),
      db.collection('businesses').doc(businessId).collection('inventory').get(),
    ]);

    if (!bizSnap.exists) {
      return NextResponse.json({ error: 'Business not found' }, { status: 404 });
    }

    return NextResponse.json({
      business: { id: bizSnap.id, ...serializeObject(bizSnap.data() || {}) },
      reviews: reviewSnap.docs.map((d) => ({ id: d.id, ...serializeObject(d.data()) })),
      offers: offerSnap.docs.map((d) => ({ id: d.id, ...serializeObject(d.data()) })),
      inventory: invSnap.docs.map((d) => ({ id: d.id, ...serializeObject(d.data()) })),
    });
  } catch (err: any) {
    const msg = String(err?.message || err || 'Failed to load business');
    const quotaExceeded = msg.includes('RESOURCE_EXHAUSTED');
    return NextResponse.json(
      { error: quotaExceeded ? 'Firestore daily read quota reached' : msg, quotaExceeded },
      { status: quotaExceeded ? 503 : 500 }
    );
  }
}
