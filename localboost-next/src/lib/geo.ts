// src/lib/geo.ts — geohash + GeoPoint proximity, Nominatim geocoding, and OSRM routing
import { geohashQueryBounds, distanceBetween } from 'geofire-common';
import { auth, db } from './firebase';
import {
  collection,
  doc,
  query,
  limit,
  orderBy,
  startAt,
  endAt,
  where,
  getDoc,
  getDocs,
  GeoPoint,
  DocumentData,
} from 'firebase/firestore';

export class FirestoreQuotaError extends Error {
  constructor(message = 'Firestore daily read quota reached (50,000 reads/day on Spark plan).') {
    super(message);
    this.name = 'FirestoreQuotaError';
  }
}

export interface GeoResult {
  id: string;
  data: DocumentData;
  distanceKm: number;
}

export interface RouteStep {
  instruction: string;
  distanceM: number;
  durationS: number;
  lat?: number;
  lng?: number;
}

export interface RouteResult {
  distanceM: number;
  durationS: number;
  geojson: GeoJSON.Geometry;
  steps: RouteStep[];
  isFallback?: boolean;
}

export const CHENNAI_CENTER = {
  lat: 13.0827,
  lng: 80.2707,
  address: 'Chennai, Tamil Nadu',
};

export function extractCoords(d: DocumentData): { lat: number; lng: number } | null {
  const rawLat =
    d.lat ?? d.latitude ?? d.geoPoint?.latitude ?? d.geoPoint?._latitude;
  const rawLng =
    d.lng ?? d.longitude ?? d.geoPoint?.longitude ?? d.geoPoint?._longitude;

  if (
    typeof rawLat === 'number' &&
    typeof rawLng === 'number' &&
    !Number.isNaN(rawLat) &&
    !Number.isNaN(rawLng) &&
    (rawLat !== 0 || rawLng !== 0)
  ) {
    return { lat: rawLat, lng: rawLng };
  }
  return null;
}

export function haversineKm(lat1: number, lng1: number, lat2: number, lng2: number): number {
  return distanceBetween([lat1, lng1], [lat2, lng2]);
}

/**
 * Query businesses from Firestore using geofire-common geohash bounds and
 * GeoPoint bounding-box queries (supporting docs without backfilled geohashes
 * and radii above 15 km), with /api/businesses fallback for unauthenticated visitors.
 */
export async function queryNearbyBusinesses(
  lat: number,
  lng: number,
  radiusKm = 60,
  maxPerBound = 100
): Promise<GeoResult[]> {
  const effectiveRadiusKm = radiusKm <= 0 ? 100 : radiusKm;
  const center: [number, number] = [lat, lng];
  const resultMap = new Map<string, GeoResult>();
  let quotaHit = false;

  const isQuotaError = (err: unknown) => {
    const msg = String((err as any)?.code || (err as any)?.message || err || '');
    return msg.includes('resource-exhausted') || msg.includes('RESOURCE_EXHAUSTED');
  };

  const upsertMerchantDoc = (docId: string, d: DocumentData) => {
    const coords = extractCoords(d) || { lat, lng };
    const distKm = distanceBetween([coords.lat, coords.lng], center);
    resultMap.set(docId, {
      id: docId,
      data: {
        ...d,
        lat: coords.lat,
        lng: coords.lng,
        address: d.address || d.locality || '',
      },
      distanceKm: distKm,
    });
  };

  const processDoc = (docId: string, d: DocumentData) => {
    if (resultMap.has(docId)) return;
    const coords = extractCoords(d);
    if (!coords) return;

    const distKm = distanceBetween([coords.lat, coords.lng], center);
    if (distKm <= effectiveRadiusKm) {
      resultMap.set(docId, {
        id: docId,
        data: {
          ...d,
          lat: coords.lat,
          lng: coords.lng,
          address: d.address || d.locality || '',
        },
        distanceKm: distKm,
      });
    }
  };

  // 1. Always merge the signed-in merchant's own doc first (1-2 reads max, never hits quota by itself)
  if (auth.currentUser) {
    try {
      const ownDocSnap = await getDoc(doc(db, 'businesses', auth.currentUser.uid));
      if (ownDocSnap.exists()) {
        upsertMerchantDoc(ownDocSnap.id, ownDocSnap.data());
      } else {
        const ownSnap = await getDocs(
          query(collection(db, 'businesses'), where('ownerUid', '==', auth.currentUser.uid), limit(5))
        );
        for (const docSnap of ownSnap.docs) {
          upsertMerchantDoc(docSnap.id, docSnap.data());
        }
      }
    } catch (ownErr) {
      if (isQuotaError(ownErr)) quotaHit = true;
    }
  }

  // 2. Query server cached Firestore endpoint first so navigation/slider changes reuse 1 regional snapshot
  try {
    const res = await fetch(
      `/api/businesses?lat=${encodeURIComponent(lat)}&lng=${encodeURIComponent(
        lng
      )}&radiusKm=${encodeURIComponent(effectiveRadiusKm)}`
    );
    if (res.ok) {
      const payload = await res.json();
      if (payload.quotaExceeded) {
        quotaHit = true;
      }
      if (Array.isArray(payload.businesses) && payload.businesses.length > 0) {
        for (const item of payload.businesses as GeoResult[]) {
          if (!resultMap.has(item.id)) {
            resultMap.set(item.id, item);
          }
        }
        return Array.from(resultMap.values()).sort((a, b) => a.distanceKm - b.distanceKm);
      }
    }
  } catch (apiErr) {
    console.warn('[GeoQuery] Server cached API failed:', apiErr);
  }

  // 3. Direct client Firestore geohash + GeoPoint fallback when signed in and not already quota-blocked
  if (auth.currentUser && !quotaHit) {
    try {
      const latDelta = Math.max(0.35, effectiveRadiusKm / 111.0);
      const lngDelta = Math.max(
        0.35,
        effectiveRadiusKm / (111.0 * Math.max(0.2, Math.cos((lat * Math.PI) / 180)))
      );
      const geoSnap = await getDocs(
        query(
          collection(db, 'businesses'),
          where('geoPoint', '>=', new GeoPoint(lat - latDelta, lng - lngDelta)),
          where('geoPoint', '<=', new GeoPoint(lat + latDelta, lng + lngDelta)),
          limit(1500)
        )
      );
      for (const docSnap of geoSnap.docs) {
        processDoc(docSnap.id, docSnap.data());
      }
    } catch (geoBoxErr) {
      if (isQuotaError(geoBoxErr)) quotaHit = true;
      console.warn('[GeoQuery] GeoPoint bounding query failed:', geoBoxErr);
    }

    if (!quotaHit) {
      try {
        const bounds = geohashQueryBounds(center, effectiveRadiusKm * 1000);
        const snapshots = await Promise.all(
          bounds.map((b) =>
            getDocs(
              query(
                collection(db, 'businesses'),
                orderBy('geohash'),
                startAt(b[0]),
                endAt(b[1]),
                limit(maxPerBound)
              )
            )
          )
        );
        for (const snap of snapshots) {
          for (const docSnap of snap.docs) {
            processDoc(docSnap.id, docSnap.data());
          }
        }
      } catch (geohashErr) {
        if (isQuotaError(geohashErr)) quotaHit = true;
        console.warn('[GeoQuery] Geohash bounds query failed:', geohashErr);
      }
    }
  }

  if (resultMap.size === 0 && quotaHit) {
    throw new FirestoreQuotaError();
  }

  return Array.from(resultMap.values()).sort((a, b) => a.distanceKm - b.distanceKm);
}

/**
 * Nominatim reverse-geocode returning human-readable address string.
 */
export async function reverseGeocode(lat: number, lng: number): Promise<string> {
  try {
    const res = await fetch(
      `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${lat}&lon=${lng}&zoom=16&addressdetails=1`,
      {
        headers: {
          'Accept-Language': 'en',
        },
      }
    );
    if (!res.ok) throw new Error('Reverse geocode failed');
    const data = await res.json();
    if (data?.display_name) {
      const parts: string[] = data.display_name.split(', ');
      return parts.slice(0, 3).join(', ');
    }
  } catch (_) {}
  return `${lat.toFixed(4)}°, ${lng.toFixed(4)}°`;
}

/**
 * Nominatim forward-search autocomplete — debounce in UI before calling.
 */
export async function searchLocation(
  queryStr: string
): Promise<Array<{ lat: number; lng: number; display: string }>> {
  if (!queryStr || queryStr.trim().length < 3) return [];
  try {
    const res = await fetch(
      `https://nominatim.openstreetmap.org/search?format=jsonv2&q=${encodeURIComponent(
        queryStr
      )}&limit=6&addressdetails=1`,
      {
        headers: {
          'Accept-Language': 'en',
        },
      }
    );
    if (!res.ok) return [];
    const items = await res.json();
    return items.map((item: DocumentData) => ({
      lat: parseFloat(item.lat),
      lng: parseFloat(item.lon),
      display: item.display_name as string,
    }));
  } catch (_) {
    return [];
  }
}

function buildManeuverInstruction(type: string, modifier: string, streetName: string): string {
  if (streetName && streetName.trim()) {
    if (type === 'turn') return `Turn ${modifier || 'onto'} ${streetName}`.trim();
    if (type === 'depart') return `Head ${modifier || 'on'} ${streetName}`.trim();
    return `${streetName}`;
  }
  const dir = modifier ? modifier.replace(/_/g, ' ') : '';
  switch (type) {
    case 'turn':
      return dir ? `Turn ${dir}` : 'Continue';
    case 'depart':
      return `Head ${dir || 'forward'}`;
    case 'arrive':
      return 'Arrive at destination';
    case 'fork':
      return `Keep ${dir || 'straight'} at the fork`;
    case 'roundabout':
    case 'rotary':
      return 'Enter the roundabout';
    case 'continue':
      return `Continue ${dir || 'straight'}`;
    default:
      return 'Continue';
  }
}

/**
 * OSRM real routing between origin and destination (walking or driving).
 */
export async function getRoute(
  originLat: number,
  originLng: number,
  destLat: number,
  destLng: number,
  mode: 'walking' | 'driving' = 'walking'
): Promise<RouteResult> {
  const profilesToTry = mode === 'walking' ? ['foot', 'driving'] : ['driving'];
  for (const osrmProfile of profilesToTry) {
    const url = `https://router.project-osrm.org/route/v1/${osrmProfile}/${originLng},${originLat};${destLng},${destLat}?steps=true&geometries=geojson&overview=full&annotations=false`;
    try {
      const controller = new AbortController();
      const timer = setTimeout(() => controller.abort(), 7000);
      const res = await fetch(url, { signal: controller.signal });
      clearTimeout(timer);

      if (res.ok) {
        const json = await res.json();
        if (json.code === 'Ok' && Array.isArray(json.routes) && json.routes.length > 0) {
          const route = json.routes[0];
          const steps: RouteStep[] = [];
          const leg = route.legs?.[0];
          if (leg && Array.isArray(leg.steps)) {
            for (const step of leg.steps) {
              const maneuver = step.maneuver || {};
              const loc = maneuver.location;
              steps.push({
                instruction: buildManeuverInstruction(
                  maneuver.type || '',
                  maneuver.modifier || '',
                  step.name || ''
                ),
                distanceM: Number(step.distance || 0),
                durationS:
                  mode === 'walking' && osrmProfile === 'driving'
                    ? Number(step.distance || 0) / 1.25
                    : Number(step.duration || 0),
                lng: Array.isArray(loc) ? loc[0] : undefined,
                lat: Array.isArray(loc) ? loc[1] : undefined,
              });
            }
          }
          const distM = Number(route.distance || 0);
          return {
            distanceM: distM,
            durationS:
              mode === 'walking' && osrmProfile === 'driving'
                ? distM / 1.25
                : Number(route.duration || 0),
            geojson: route.geometry,
            steps,
            isFallback: false,
          };
        }
      }
    } catch (err) {
      console.warn(`[OSRM:${osrmProfile}] Routing request failed:`, err);
    }
  }

  const distKm = distanceBetween([originLat, originLng], [destLat, destLng]);
  const distM = distKm * 1000;
  const speedKmh = mode === 'walking' ? 4.5 : 28.0;
  const durationS = (distKm / speedKmh) * 3600;

  return {
    distanceM: distM,
    durationS,
    geojson: {
      type: 'LineString',
      coordinates: [
        [originLng, originLat],
        [destLng, destLat],
      ],
    },
    steps: [
      {
        instruction: 'Head toward destination',
        distanceM: distM,
        durationS,
        lat: originLat,
        lng: originLng,
      },
      {
        instruction: 'Arrive at destination',
        distanceM: 0,
        durationS: 0,
        lat: destLat,
        lng: destLng,
      },
    ],
    isFallback: true,
  };
}
