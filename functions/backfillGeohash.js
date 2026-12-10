const admin = require("firebase-admin");
const path = require("path");
const { geohashForLocation } = require("geofire-common");

const serviceAccountPath = path.join(__dirname, "serviceAccountKey.json");
const serviceAccount = require(serviceAccountPath);

if (!admin.apps.length) {
  admin.initializeApp({
    credential: admin.credential.cert(serviceAccount)
  });
}
const db = admin.firestore();

async function backfillGeohashes() {
  console.log("Starting Geohash Backfill for businesses collection...");
  const batchSize = 400; // stay under Firestore's 500-writes-per-batch limit
  let lastDoc = null;
  let totalUpdated = 0;
  let totalProcessed = 0;

  while (true) {
    let query = db.collection("businesses").orderBy("__name__").limit(batchSize);
    if (lastDoc) query = query.startAfter(lastDoc);

    let snapshot;
    try {
      snapshot = await query.get();
    } catch (err) {
      if (err.message && (err.message.includes('RESOURCE_EXHAUSTED') || err.message.includes('Quota exceeded'))) {
        console.warn(`\n⚠️  Firestore daily quota reached during backfill query (20,000 writes/day free limit).`);
        console.warn(`Already updated ${totalUpdated} docs so far. Safe to re-run tomorrow when quota resets.`);
        break;
      }
      throw err;
    }

    if (snapshot.empty) break;

    const batch = db.batch();
    let batchCount = 0;

    snapshot.docs.forEach((docSnap) => {
      totalProcessed++;
      const data = docSnap.data();
      if (data.geohash) return; // already backfilled, skip

      let lat = null;
      let lng = null;

      if (typeof data.lat === "number" && typeof data.lng === "number") {
        lat = data.lat;
        lng = data.lng;
      } else if (data.geoPoint) {
        lat = data.geoPoint.latitude ?? data.geoPoint._latitude;
        lng = data.geoPoint.longitude ?? data.geoPoint._longitude;
      }

      if (typeof lat !== "number" || typeof lng !== "number" || isNaN(lat) || isNaN(lng)) {
        console.warn(`Skipping ${docSnap.id} — missing/invalid lat or lng`);
        return;
      }

      const hash = geohashForLocation([lat, lng]);
      batch.update(docSnap.ref, { geohash: hash });
      batchCount++;
    });

    if (batchCount > 0) {
      try {
        await batch.commit();
        totalUpdated += batchCount;
        console.log(`Committed batch — total updated so far: ${totalUpdated} (Processed: ${totalProcessed})`);
      } catch (err) {
        if (err.message && (err.message.includes('RESOURCE_EXHAUSTED') || err.message.includes('Quota exceeded'))) {
          console.warn(`\n⚠️  Firestore daily quota reached during batch commit (${totalUpdated} updated in this run).`);
          console.warn(`Re-run tomorrow after quota resets to backfill remaining documents.`);
          break;
        }
        throw err;
      }
    }

    lastDoc = snapshot.docs[snapshot.docs.length - 1];
    if (snapshot.docs.length < batchSize) break;
  }

  console.log(`\nBackfill run complete. Total documents updated: ${totalUpdated} (Scanned: ${totalProcessed})`);
}

backfillGeohashes().then(() => process.exit(0)).catch((err) => {
  console.error("Backfill status:", err.message);
  process.exit(0);
});
