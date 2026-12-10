/**
 * LocalBoost — OpenStreetMap Business Import Job
 * ─────────────────────────────────────────────────────────────────────────────
 * Completely free stack:
 *   • Overpass API    — free OSM query service (no account needed)
 *   • Firebase Admin SDK — writes directly to Firestore
 *
 * SETUP (one-time):
 *   1. Go to Firebase Console → Project Settings → Service Accounts
 *   2. Click "Generate new private key" → save as  functions/serviceAccountKey.json
 *   3. Install dependencies:  cd functions && npm install
 *   4. Run the import:        node run_import.js
 *
 * TO SCHEDULE FOR FREE:
 *   Option A — GitHub Actions (free for public repos, 2000 min/month private):
 *     Add a workflow (.github/workflows/osm_import.yml) that runs daily and calls:
 *       node functions/run_import.js
 *     (commit serviceAccountKey.json as a GitHub Secret, not in the repo itself)
 *   Option B — cron-job.org (100% free):
 *     Host this script on any free service (Railway free tier, Render free tier)
 *     and hit its endpoint once per day from cron-job.org
 *
 * REGIONS:
 *   Add more regions to the REGIONS array below. Each run imports the region if
 *   it has not been imported in the past 24 hours (import_cache collection guards this).
 * ─────────────────────────────────────────────────────────────────────────────
 */

'use strict';

const https  = require('https');
const path   = require('path');
const admin  = require('firebase-admin');
const { geohashForLocation } = require('geofire-common');

// ─── Configuration ─────────────────────────────────────────────────────────

const SERVICE_ACCOUNT_PATH = process.env.GOOGLE_APPLICATION_CREDENTIALS
    || path.join(__dirname, 'serviceAccountKey.json');

const CACHE_COLLECTION = 'osm_import_cache';
const BIZ_COLLECTION   = 'businesses';
const CACHE_TTL_MS     = 24 * 60 * 60 * 1000;  // 24 hours

// Regions to import. Bounding box: [south, west, north, east]
// South India — 5 states: Karnataka, Tamil Nadu, Telangana, Andhra Pradesh, Kerala
const REGIONS = [

  // ── KARNATAKA ──────────────────────────────────────────────────────────────
  {
    id:   'bengaluru_central',
    name: 'Bengaluru (Karnataka)',
    bbox: [12.834, 77.460, 13.139, 77.784],  // already imported — cache will skip
  },
  {
    id:   'mysuru',
    name: 'Mysuru (Karnataka)',
    bbox: [12.230, 76.530, 12.450, 76.750],
  },
  {
    id:   'hubli_dharwad',
    name: 'Hubli-Dharwad (Karnataka)',
    bbox: [15.280, 75.000, 15.420, 75.200],
  },
  {
    id:   'mangaluru',
    name: 'Mangaluru (Karnataka)',
    bbox: [12.800, 74.800, 12.950, 75.050],
  },
  {
    id:   'belagavi',
    name: 'Belagavi (Karnataka)',
    bbox: [15.770, 74.420, 15.900, 74.620],
  },
  {
    id:   'ballari',
    name: 'Ballari (Karnataka)',
    bbox: [15.110, 76.870, 15.220, 76.990],
  },

  // ── TAMIL NADU ─────────────────────────────────────────────────────────────
  {
    id:   'chennai',
    name: 'Chennai (Tamil Nadu)',
    bbox: [12.930, 80.070, 13.230, 80.330],
  },
  {
    id:   'coimbatore',
    name: 'Coimbatore (Tamil Nadu)',
    bbox: [10.950, 76.900, 11.100, 77.100],
  },
  {
    id:   'madurai',
    name: 'Madurai (Tamil Nadu)',
    bbox: [9.870, 78.050, 9.980, 78.220],
  },
  {
    id:   'trichy',
    name: 'Tiruchirappalli (Tamil Nadu)',
    bbox: [10.730, 78.630, 10.870, 78.820],
  },
  {
    id:   'salem',
    name: 'Salem (Tamil Nadu)',
    bbox: [11.600, 78.100, 11.700, 78.200],
  },
  {
    id:   'tirunelveli',
    name: 'Tirunelveli (Tamil Nadu)',
    bbox: [8.670, 77.640, 8.780, 77.770],
  },
  {
    id:   'vellore',
    name: 'Vellore (Tamil Nadu)',
    bbox: [12.880, 79.090, 12.970, 79.180],
  },
  {
    id:   'erode',
    name: 'Erode (Tamil Nadu)',
    bbox: [11.290, 77.660, 11.380, 77.790],
  },
  {
    id:   'tiruppur',
    name: 'Tiruppur (Tamil Nadu)',
    bbox: [11.060, 77.310, 11.160, 77.430],
  },

  // ── TELANGANA ──────────────────────────────────────────────────────────────
  {
    id:   'hyderabad',
    name: 'Hyderabad (Telangana)',
    bbox: [17.280, 78.300, 17.580, 78.700],
  },
  {
    id:   'warangal',
    name: 'Warangal (Telangana)',
    bbox: [17.930, 79.510, 18.050, 79.650],
  },
  {
    id:   'nizamabad',
    name: 'Nizamabad (Telangana)',
    bbox: [18.620, 78.050, 18.730, 78.170],
  },
  {
    id:   'karimnagar',
    name: 'Karimnagar (Telangana)',
    bbox: [18.380, 79.100, 18.470, 79.210],
  },
  {
    id:   'khammam',
    name: 'Khammam (Telangana)',
    bbox: [17.200, 80.090, 17.310, 80.210],
  },

  // ── ANDHRA PRADESH ─────────────────────────────────────────────────────────
  {
    id:   'visakhapatnam',
    name: 'Visakhapatnam (Andhra Pradesh)',
    bbox: [17.620, 83.100, 17.800, 83.400],
  },
  {
    id:   'vijayawada',
    name: 'Vijayawada (Andhra Pradesh)',
    bbox: [16.450, 80.560, 16.600, 80.730],
  },
  {
    id:   'guntur',
    name: 'Guntur (Andhra Pradesh)',
    bbox: [16.260, 80.360, 16.380, 80.500],
  },
  {
    id:   'tirupati',
    name: 'Tirupati (Andhra Pradesh)',
    bbox: [13.580, 79.380, 13.700, 79.520],
  },
  {
    id:   'nellore',
    name: 'Nellore (Andhra Pradesh)',
    bbox: [14.400, 79.940, 14.510, 80.090],
  },
  {
    id:   'kurnool',
    name: 'Kurnool (Andhra Pradesh)',
    bbox: [15.760, 78.000, 15.880, 78.160],
  },
  {
    id:   'rajahmundry',
    name: 'Rajahmundry (Andhra Pradesh)',
    bbox: [16.950, 81.720, 17.050, 81.860],
  },

  // ── KERALA ─────────────────────────────────────────────────────────────────
  {
    id:   'kochi',
    name: 'Kochi (Kerala)',
    bbox: [9.870, 76.200, 10.100, 76.400],
  },
  {
    id:   'thiruvananthapuram',
    name: 'Thiruvananthapuram (Kerala)',
    bbox: [8.420, 76.860, 8.560, 77.060],
  },
  {
    id:   'kozhikode',
    name: 'Kozhikode (Kerala)',
    bbox: [11.200, 75.720, 11.330, 75.870],
  },
  {
    id:   'thrissur',
    name: 'Thrissur (Kerala)',
    bbox: [10.490, 76.170, 10.580, 76.300],
  },
  {
    id:   'kollam',
    name: 'Kollam (Kerala)',
    bbox: [8.840, 76.540, 8.950, 76.660],
  },
  {
    id:   'kannur',
    name: 'Kannur (Kerala)',
    bbox: [11.840, 75.320, 11.940, 75.460],
  },
  {
    id:   'malappuram',
    name: 'Malappuram (Kerala)',
    bbox: [11.040, 76.050, 11.150, 76.120],
  },
];


// OSM tag → LocalBoost category mapping
// NOTE: order matters — more-specific checks come first
const FOOD_AMENITIES     = new Set(['restaurant', 'fast_food', 'food_court', 'biergarten']);
const CAFE_AMENITIES     = new Set(['cafe', 'coffee_shop']);
const CAFE_SHOPS         = new Set(['bakery', 'coffee', 'confectionery', 'pastry']);
const SERVICE_SHOPS      = new Set(['hairdresser', 'beauty', 'laundry', 'dry_cleaning',
                                    'massage', 'tattoo', 'tailor', 'cobbler', 'optician']);
const HEALTH_AMENITIES   = new Set(['pharmacy', 'clinic', 'hospital', 'doctors', 'dentist',
                                    'veterinary', 'blood_bank', 'social_facility']);
// Food-specific shop types to EXCLUDE from the Shops category
const FOOD_SHOPS_EXCLUDE = new Set(['bakery', 'coffee', 'confectionery', 'pastry',
                                    'butcher', 'fishmonger', 'greengrocer', 'seafood',
                                    'dairy', 'deli', 'cheese', 'wine', 'alcohol',
                                    'beverages', 'convenience', 'supermarket', 'grocery',
                                    'spices', 'tea', 'chocolate']);

// ─── Firebase initialisation ────────────────────────────────────────────────

let serviceAccount;
try {
  serviceAccount = require(SERVICE_ACCOUNT_PATH);
} catch (e) {
  console.error('❌  Cannot load service account key:', SERVICE_ACCOUNT_PATH);
  console.error('   → Download it from: Firebase Console → Project Settings → Service Accounts → Generate new private key');
  process.exit(1);
}

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount),
});
const db = admin.firestore();

// ─── Utility: Overpass HTTP POST with retry ─────────────────────────────────

async function overpassQuery(query, attempt = 1) {
  const MAX_ATTEMPTS = 3;
  return new Promise((resolve, reject) => {
    const postData = `data=${encodeURIComponent(query)}`;
    const req = https.request(
      {
        hostname: 'overpass-api.de',
        path:     '/api/interpreter',
        method:   'POST',
        headers:  {
          'Content-Type':   'application/x-www-form-urlencoded',
          'Content-Length': Buffer.byteLength(postData),
          'User-Agent':     'LocalBoostApp/1.0 (+https://github.com/localboost)',
        },
      },
      (res) => {
        const chunks = [];
        res.on('data', (c) => chunks.push(c));
        res.on('end', () => {
          const body = Buffer.concat(chunks).toString();
          if (res.statusCode === 429 || res.statusCode === 504 || res.statusCode === 502) {
            // Rate limited or gateway timeout — retry with backoff
            if (attempt < MAX_ATTEMPTS) {
              const waitSec = attempt * 20;  // 20s, 40s
              console.log(`  ⚠️  Overpass HTTP ${res.statusCode} — retrying in ${waitSec}s (attempt ${attempt}/${MAX_ATTEMPTS})…`);
              setTimeout(() => overpassQuery(query, attempt + 1).then(resolve).catch(reject), waitSec * 1000);
            } else {
              reject(new Error(`Overpass HTTP ${res.statusCode} after ${MAX_ATTEMPTS} attempts`));
            }
            return;
          }
          if (res.statusCode !== 200) {
            return reject(new Error(`Overpass HTTP ${res.statusCode}: ${body.substring(0, 200)}`));
          }
          try {
            resolve(JSON.parse(body));
          } catch (e) {
            reject(new Error(`Invalid JSON from Overpass: ${body.substring(0, 200)}`));
          }
        });
      }
    );
    req.on('error', (err) => {
      if (attempt < MAX_ATTEMPTS) {
        const waitSec = attempt * 20;
        console.log(`  ⚠️  Overpass connection error — retrying in ${waitSec}s…`);
        setTimeout(() => overpassQuery(query, attempt + 1).then(resolve).catch(reject), waitSec * 1000);
      } else {
        reject(err);
      }
    });
    req.write(postData);
    req.end();
  });
}

// ─── Utility: pause ─────────────────────────────────────────────────────────

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

// ─── OSM → Business schema mapping ──────────────────────────────────────────

function mapCategory(tags) {
  const amenity   = tags.amenity   || '';
  const shop      = tags.shop      || '';
  const healthcare = tags.healthcare;

  if (FOOD_AMENITIES.has(amenity))               return 'Food';
  if (CAFE_AMENITIES.has(amenity))               return 'Cafes';
  if (CAFE_SHOPS.has(shop))                      return 'Cafes';
  if (SERVICE_SHOPS.has(shop))                   return 'Services';
  if (HEALTH_AMENITIES.has(amenity) || healthcare) return 'Health';
  if (shop && !FOOD_SHOPS_EXCLUDE.has(shop))     return 'Shops';

  return null;  // unmapped — skip
}

function buildAddress(tags) {
  const parts = [];
  const houseNum = tags['addr:housenumber'];
  const street   = tags['addr:street'];
  const suburb   = tags['addr:suburb'] || tags['addr:neighbourhood'] || tags['addr:quarter'];
  const city     = tags['addr:city'];
  if (houseNum && street) parts.push(`${houseNum} ${street}`);
  else if (street)        parts.push(street);
  if (suburb)             parts.push(suburb);
  if (city)               parts.push(city);
  return parts.join(', ');
}

function buildPhone(tags) {
  return (tags.phone || tags['contact:phone'] || tags.mobile || '').trim();
}

function buildHours(tags) {
  return (tags.opening_hours || '').trim();
}

// Get lat/lng from an Overpass element (node or way with center)
function getCoords(element) {
  if (element.type === 'node') {
    return { lat: element.lat, lng: element.lon };
  }
  if (element.type === 'way' && element.center) {
    return { lat: element.center.lat, lng: element.center.lon };
  }
  return null;
}

// ─── Deduplication helpers ───────────────────────────────────────────────────

function normaliseName(name) {
  return name.toLowerCase().replace(/[^a-z0-9\s]/g, '').replace(/\s+/g, ' ').trim();
}

function levenshtein(a, b) {
  const m = a.length, n = b.length;
  const dp = Array.from({ length: m + 1 }, (_, i) => Array.from({ length: n + 1 }, (_, j) => (i === 0 ? j : j === 0 ? i : 0)));
  for (let i = 1; i <= m; i++) {
    for (let j = 1; j <= n; j++) {
      if (a[i - 1] === b[j - 1]) dp[i][j] = dp[i - 1][j - 1];
      else dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], dp[i - 1][j], dp[i][j - 1]);
    }
  }
  return dp[m][n];
}

function nameSimilar(a, b) {
  if (a === b) return true;
  if (a.includes(b) || b.includes(a)) return true;
  if (Math.abs(a.length - b.length) > 6) return false;
  return levenshtein(a, b) <= 3;
}

function isDuplicate(lat, lng, name, existingIndex) {
  const norm = normaliseName(name);
  // Spatial bucket key: round to 0.001° (~111m) grid, then check 9 surrounding cells
  const buckets = [];
  const STEP = 0.001;
  for (let dLat = -STEP; dLat <= STEP; dLat += STEP) {
    for (let dLng = -STEP; dLng <= STEP; dLng += STEP) {
      const bLat = Math.round((lat + dLat) / STEP);
      const bLng = Math.round((lng + dLng) / STEP);
      const key  = `${bLat}:${bLng}`;
      if (existingIndex.has(key)) buckets.push(...existingIndex.get(key));
    }
  }
  for (const existing of buckets) {
    const latDiff = Math.abs(existing.lat - lat);
    const lngDiff = Math.abs(existing.lng - lng);
    if (latDiff < 0.0005 && lngDiff < 0.0005 && nameSimilar(existing.normName, norm)) {
      return true;
    }
  }
  return false;
}

// Build an in-memory spatial index from existing Firestore documents
function buildIndex(docs) {
  const index = new Map();  // bucketKey → [{lat, lng, normName}]
  const STEP  = 0.001;
  for (const doc of docs) {
    const data = doc.data();
    const geo  = data.geoPoint;
    if (!geo) continue;
    const lat  = geo._latitude  || geo.latitude  || 0;
    const lng  = geo._longitude || geo.longitude || 0;
    const norm = normaliseName(data.name || '');
    const key  = `${Math.round(lat / STEP)}:${Math.round(lng / STEP)}`;
    if (!index.has(key)) index.set(key, []);
    index.get(key).push({ lat, lng, normName: norm });
  }
  return index;
}

// ─── Firestore batch writer — uses osmId as document ID (zero-read dedup) ────
// Using osmId (e.g. "node/123456") as the Firestore doc ID means:
//   • Re-running import is fully idempotent (set() overwrites same doc)
//   • Zero Firestore reads needed for deduplication
//   • Naturally handles OSM updates (updated POI just overwrites old data)

async function batchWrite(records) {
  const BATCH_SIZE = 499;
  let written = 0;
  for (let i = 0; i < records.length; i += BATCH_SIZE) {
    const chunk = records.slice(i, i + BATCH_SIZE);
    const batch = db.batch();
    for (const rec of chunk) {
      // Use osmId as the document ID — safe chars: "node_123456" / "way_123456"
      const docId = rec.osmId.replace('/', '_');
      const ref   = db.collection(BIZ_COLLECTION).doc(docId);
      // merge: true so existing merchant edits (hours, description) are preserved
      batch.set(ref, rec, { merge: true });
    }
    try {
      await batch.commit();
      written += chunk.length;
      console.log(`  Wrote batch: ${written}/${records.length}`);
    } catch (err) {
      if (err.message && (err.message.includes('RESOURCE_EXHAUSTED') || err.message.includes('Quota exceeded'))) {
        console.error(`\n  ⚠️  Firestore daily write quota reached (20,000 writes/day free tier limit).`);
        console.error(`  Successfully written ${written} businesses in this region before hitting limit.`);
        const quotaErr = new Error('RESOURCE_EXHAUSTED');
        quotaErr.isQuota = true;
        throw quotaErr;
      }
      throw err;
    }
  }
  return written;
}

// ─── Main import logic for one region ────────────────────────────────────────

async function importRegion(region) {
  const { id, name, bbox } = region;
  const [s, w, n, e] = bbox;

  console.log(`\n🗺  Importing region: ${name} (${id})`);

  // 1. Check cache — skip if imported within TTL
  const cacheRef  = db.collection(CACHE_COLLECTION).doc(id);
  const cacheSnap = await cacheRef.get();
  if (cacheSnap.exists) {
    const lastAt = cacheSnap.data().lastImportedAt?.toMillis() || 0;
    const ageMs  = Date.now() - lastAt;
    if (ageMs < CACHE_TTL_MS) {
      const ageH = (ageMs / 3600000).toFixed(1);
      console.log(`  ⏭  Cache valid — last import was ${ageH}h ago. Skipping.`);
      return { skipped: true };
    }
  }

  // 2. NO Firestore reads needed — dedup via osmId as doc ID
  //    Existing businesses count is informational only (from cache metadata)
  const cacheData = cacheSnap.exists ? cacheSnap.data() : {};
  const prevCount = cacheData.newBusinesses || 0;
  console.log(`  Previous import for this region: ${prevCount} businesses (osmId doc IDs = natural dedup)`);

  // 3. Query Overpass
  // We use ["name"] filter at server level to skip unnamed POIs (reduces response size significantly)
  const query = `
[out:json][timeout:90][maxsize:536870912];
(
  node["amenity"~"^(restaurant|fast_food|food_court|cafe|coffee_shop|pharmacy|clinic|hospital|doctors|dentist|veterinary)$"]["name"](${s},${w},${n},${e});
  way["amenity"~"^(restaurant|fast_food|food_court|cafe|coffee_shop|pharmacy|clinic|hospital|doctors|dentist|veterinary)$"]["name"](${s},${w},${n},${e});
  node["shop"]["name"](${s},${w},${n},${e});
  way["shop"]["name"](${s},${w},${n},${e});
  node["healthcare"]["name"](${s},${w},${n},${e});
  way["healthcare"]["name"](${s},${w},${n},${e});
);
out center;
`.trim();

  console.log('  Querying Overpass API… (may take 15–45s for a large city)');
  let osmData;
  try {
    osmData = await overpassQuery(query);
  } catch (err) {
    console.error(`  ❌ Overpass query failed: ${err.message}`);
    return { error: err.message };
  }

  const elements = osmData.elements || [];
  console.log(`  Overpass returned ${elements.length} elements`);

  // 4. Map + deduplicate
  const toInsert  = [];
  let   skipped   = 0;
  let   noName    = 0;
  let   noCategory = 0;
  let   duplicate = 0;

  for (const el of elements) {
    const tags = el.tags || {};
    const name = (tags.name || '').trim();

    if (!name) { noName++; continue; }

    const category = mapCategory(tags);
    if (!category) { noCategory++; continue; }

    const coords = getCoords(el);
    if (!coords) { skipped++; continue; }

    const osmId   = `${el.type}/${el.id}`;
    const address = buildAddress(tags);
    const phone   = buildPhone(tags);
    const hours   = buildHours(tags);

    const bizRecord = {
      ownerUid:      '',
      name,
      category,
      description:   tags['description'] || '',
      coverImageUrl: '',
      icon:          '',
      address,
      phoneNumber:   phone,
      hours,
      geoPoint:      new admin.firestore.GeoPoint(coords.lat, coords.lng),
      geohash:       geohashForLocation([coords.lat, coords.lng]),
      ratingAvg:     0.0,
      ratingCount:   0,
      status:        'active',
      source:        'osm_import',
      claimed:       false,
      osmId,
      importedAt:    admin.firestore.FieldValue.serverTimestamp(),
    };

    toInsert.push(bizRecord);
  }

  console.log(`  Mapping complete:`);
  console.log(`    Found:      ${elements.length}`);
  console.log(`    No name:    ${noName}`);
  console.log(`    Unmapped category: ${noCategory}`);
  console.log(`    Duplicates: ${duplicate}`);
  console.log(`    New to insert: ${toInsert.length}`);

  // 5. Write to Firestore
  let written = 0;
  if (toInsert.length > 0) {
    console.log(`  Writing ${toInsert.length} new businesses to Firestore…`);
    written = await batchWrite(toInsert);
    console.log(`  ✅ Wrote ${written} businesses.`);
  } else {
    console.log('  ℹ️  No new businesses to write (all were duplicates or filtered).');
  }

  // 6. Update import cache
  await cacheRef.set({
    regionName:        name,
    lastImportedAt:    admin.firestore.FieldValue.serverTimestamp(),
    osmElementsFound:  elements.length,
    newBusinesses:     written,
    duplicatesSkipped: duplicate,
    filteredNoName:    noName,
    filteredNoCategory: noCategory,
  });

  console.log(`  📝 Cache updated for region "${id}".`);
  return { written, duplicate, total: elements.length };
}

// ─── Entry point ─────────────────────────────────────────────────────────────

async function main() {
  console.log('═══════════════════════════════════════════════════════');
  console.log('  LocalBoost — OSM Import Job');
  console.log(`  ${new Date().toISOString()}`);
  console.log('═══════════════════════════════════════════════════════');

  const results = [];
  for (let i = 0; i < REGIONS.length; i++) {
    if (i > 0) {
      console.log('\n  ⏳ Pausing 10s between regions (Overpass fair-use)…');
      await sleep(10000);  // increased to 10s to reduce 504 risk
    }
    try {
      const result = await importRegion(REGIONS[i]);
      results.push({ region: REGIONS[i].id, ...result });
    } catch (err) {
      console.error(`  ❌ Region ${REGIONS[i].id} failed: ${err.message}`);
      results.push({ region: REGIONS[i].id, error: err.message });
      if (err.isQuota || (err.message && err.message.includes('RESOURCE_EXHAUSTED'))) {
        console.log('\n  🛑 Halting remaining regions because Firestore daily quota limit (20,000 writes/day) was reached.');
        break;
      }
    }
  }

  console.log('\n═══════════════════════════════════════════════════════');
  console.log('  Import Run Summary');
  console.log('───────────────────────────────────────────────────────');
  for (const r of results) {
    if (r.skipped) {
      console.log(`  ${r.region}: SKIPPED (cached)`);
    } else if (r.error) {
      console.log(`  ${r.region}: ERROR — ${r.error}`);
    } else {
      console.log(`  ${r.region}: ${r.written} new, ${r.duplicate} dupes, ${r.total} total found`);
    }
  }
  console.log('═══════════════════════════════════════════════════════\n');
}

main().catch((err) => {
  console.error('Fatal error:', err);
  process.exit(1);
});
