'use client';

import React, { createContext, useContext, useEffect, useState } from 'react';
import {
  onAuthStateChanged,
  signOut as firebaseSignOut,
  User,
} from 'firebase/auth';
import { doc, getDoc, setDoc } from 'firebase/firestore';
import { auth, db } from '@/lib/firebase';

export interface UserProfile {
  uid: string;
  email: string;
  firstName: string;
  lastName: string;
  name?: string;
  username: string;
  phone: string;
  role: 'customer' | 'business_owner' | 'admin';
  photoURL?: string;
  loyaltyPoints: number;
  dealsUsed: number;
  totalSaved: number;
  reviewsCount: number;
  businessName?: string;
}

interface AuthContextType {
  user: User | null;
  profile: UserProfile | null;
  loading: boolean;
  role: 'customer' | 'business_owner' | 'admin' | null;
  signOut: () => Promise<void>;
  refreshProfile: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType>({
  user: null,
  profile: null,
  loading: true,
  role: null,
  signOut: async () => {},
  refreshProfile: async () => {},
});

export function normalizeRole(rawRole?: string, hasBusinessDoc?: boolean): 'customer' | 'business_owner' | 'admin' {
  const r = (rawRole || '').toLowerCase().trim();
  if (r === 'admin') return 'admin';
  if (hasBusinessDoc || r === 'business_owner' || r === 'business' || r === 'owner') {
    return 'business_owner';
  }
  return 'customer';
}

function splitName(data: Record<string, any>, fallbackEmail?: string | null, fallbackDisplay?: string | null) {
  if (data.firstName) {
    return {
      firstName: String(data.firstName),
      lastName: String(data.lastName || ''),
      fullName: `${data.firstName} ${data.lastName || ''}`.trim(),
    };
  }
  const raw = String(data.name || fallbackDisplay || (fallbackEmail ? fallbackEmail.split('@')[0] : 'User')).trim();
  const parts = raw.split(/\s+/);
  return {
    firstName: parts[0] || 'User',
    lastName: parts.slice(1).join(' '),
    fullName: raw,
  };
}

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
  const [user, setUser] = useState<User | null>(null);
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(true);

  const fetchProfile = async (firebaseUser: User) => {
    const uid = firebaseUser.uid;
    try {
      // Check both /users/{uid} and /businesses/{uid} to match Android FirebaseAuthRepository.kt
      const [userSnap, bizSnap] = await Promise.all([
        getDoc(doc(db, 'users', uid)),
        getDoc(doc(db, 'businesses', uid)),
      ]);

      const bizExists = bizSnap.exists();
      const userData = userSnap.exists() ? userSnap.data() : {};
      const bizData = bizExists ? bizSnap.data() : {};
      const merged = { ...userData, ...bizData };

      const normalizedRole = normalizeRole(userData.role || bizData.role, bizExists);
      const { firstName, lastName, fullName } = splitName(
        merged,
        firebaseUser.email,
        firebaseUser.displayName
      );

      if (userSnap.exists() || bizExists) {
        setProfile({
          uid,
          email: merged.email || firebaseUser.email || '',
          firstName,
          lastName,
          name: fullName,
          username: merged.username || fullName.toLowerCase().replace(/\s+/g, ''),
          phone: merged.phone || merged.phoneNumber || '',
          role: normalizedRole,
          photoURL: merged.photoURL || merged.photoUrl || firebaseUser.photoURL || '',
          loyaltyPoints: Number(userData.loyaltyPoints ?? 0),
          dealsUsed: Number(userData.dealsUsed ?? 0),
          totalSaved: Number(userData.totalSaved ?? 0),
          reviewsCount: Number(userData.reviewsCount ?? 0),
          businessName: bizData.name || undefined,
        });
      } else {
        const skeleton: Omit<UserProfile, 'uid'> = {
          email: firebaseUser.email ?? '',
          firstName,
          lastName,
          name: fullName,
          username: fullName.toLowerCase().replace(/\s+/g, ''),
          phone: '',
          role: 'customer',
          photoURL: firebaseUser.photoURL ?? '',
          loyaltyPoints: 0,
          dealsUsed: 0,
          totalSaved: 0,
          reviewsCount: 0,
        };
        await setDoc(doc(db, 'users', uid), skeleton).catch(() => {});
        setProfile({ uid, ...skeleton });
      }
    } catch (err) {
      console.error('[AuthContext] fetchProfile fallback:', err);
      const { firstName, lastName, fullName } = splitName(
        {},
        firebaseUser.email,
        firebaseUser.displayName
      );
      setProfile({
        uid,
        email: firebaseUser.email ?? '',
        firstName,
        lastName,
        name: fullName,
        username: fullName.toLowerCase().replace(/\s+/g, ''),
        phone: '',
        role: 'customer',
        photoURL: firebaseUser.photoURL ?? '',
        loyaltyPoints: 0,
        dealsUsed: 0,
        totalSaved: 0,
        reviewsCount: 0,
      });
    }
  };

  const refreshProfile = async () => {
    if (auth.currentUser) await fetchProfile(auth.currentUser);
  };

  useEffect(() => {
    const unsub = onAuthStateChanged(auth, async (firebaseUser) => {
      setLoading(true);
      if (firebaseUser) {
        setUser(firebaseUser);
        await fetchProfile(firebaseUser);
      } else {
        setUser(null);
        setProfile(null);
      }
      setLoading(false);
    });
    return () => unsub();
  }, []);

  const signOut = async () => {
    await firebaseSignOut(auth);
    setUser(null);
    setProfile(null);
  };

  const role = profile?.role ?? null;

  return (
    <AuthContext.Provider value={{ user, profile, role, loading, signOut, refreshProfile }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
