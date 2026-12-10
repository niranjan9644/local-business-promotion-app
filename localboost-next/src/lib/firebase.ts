// src/lib/firebase.ts
import { initializeApp, getApps } from 'firebase/app';
import { getAuth } from 'firebase/auth';
import { getFirestore } from 'firebase/firestore';
import { getStorage } from 'firebase/storage';
import { getFunctions, httpsCallable } from 'firebase/functions';

const firebaseConfig = {
  apiKey: process.env.NEXT_PUBLIC_FIREBASE_API_KEY || 'AIzaSyCIPlaceholderKeyForStaticBuildOnly',
  authDomain: process.env.NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN || 'localboost-ci.firebaseapp.com',
  projectId: process.env.NEXT_PUBLIC_FIREBASE_PROJECT_ID || 'localboost-ci',
  storageBucket: process.env.NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET || 'localboost-ci.firebasestorage.app',
  messagingSenderId: process.env.NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID || '100000000000',
  appId: process.env.NEXT_PUBLIC_FIREBASE_APP_ID || '1:100000000000:web:1111111111111111',
};

const app = getApps().length === 0 ? initializeApp(firebaseConfig) : getApps()[0];

export const auth = getAuth(app);
export const db = getFirestore(app);
export const storage = getStorage(app);
export const functions = getFunctions(app);

export async function callSendOtpEmail(email: string): Promise<{ success: boolean }> {
  const fn = httpsCallable<{ email: string }, { success: boolean }>(functions, 'sendOtpEmail');
  const res = await fn({ email });
  return res.data;
}

export async function callVerifyOtpEmail(
  email: string,
  code: string
): Promise<{ success: boolean }> {
  const fn = httpsCallable<{ email: string; code: string }, { success: boolean }>(
    functions,
    'verifyOtpEmail'
  );
  const res = await fn({ email, code });
  return res.data;
}

export default app;
