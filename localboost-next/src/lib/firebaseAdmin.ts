// src/lib/firebaseAdmin.ts
import fs from 'fs';
import path from 'path';
import { initializeApp, getApps, cert, ServiceAccount } from 'firebase-admin/app';
import { getFirestore, GeoPoint, Firestore } from 'firebase-admin/firestore';

function getServiceAccount(): ServiceAccount | null {
  if (process.env.FIREBASE_SERVICE_ACCOUNT_KEY) {
    try {
      return JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT_KEY);
    } catch (_) {}
  }

  const candidates = [
    path.resolve(process.cwd(), '../functions/serviceAccountKey.json'),
    path.resolve(process.cwd(), 'functions/serviceAccountKey.json'),
  ];

  for (const candidate of candidates) {
    if (fs.existsSync(candidate)) {
      return JSON.parse(fs.readFileSync(candidate, 'utf-8'));
    }
  }
  return null;
}

export function getAdminDb(): Firestore | null {
  if (getApps().length === 0) {
    const sa = getServiceAccount();
    if (!sa) return null;
    initializeApp({
      credential: cert(sa),
    });
  }
  return getFirestore();
}

export { GeoPoint };
