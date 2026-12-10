'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { doc, setDoc } from 'firebase/firestore';
import { updateProfile } from 'firebase/auth';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';

export default function EditProfilePage() {
  const router = useRouter();
  const { user, profile, refreshProfile } = useAuth();

  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [phone, setPhone] = useState('');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  useEffect(() => {
    if (!user) {
      router.push('/auth/login');
      return;
    }
    if (profile) {
      setFirstName(profile.firstName || '');
      setLastName(profile.lastName || '');
      setPhone(profile.phone || '');
    }
  }, [user, profile, router]);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setSaving(true);
    setError('');
    setSuccess(false);

    try {
      // Update Auth displayName
      await updateProfile(user, {
        displayName: `${firstName} ${lastName}`.trim(),
      });

      // Update Firestore users document (create/merge if Android account only had businesses/{uid})
      await setDoc(
        doc(db, 'users', user.uid),
        {
          firstName,
          lastName,
          name: `${firstName} ${lastName}`.trim(),
          phone,
          email: user.email || '',
          role: profile?.role || 'customer',
        },
        { merge: true }
      );

      await refreshProfile();
      setSuccess(true);
    } catch (err: any) {
      setError(err.message || 'Failed to update profile.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#FBF7F0] pb-8">
      <div className="navy-header px-5 pt-12 pb-5">
        <div className="flex items-center gap-3">
          <button
            onClick={() => router.back()}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <div>
            <h1 className="text-white font-black text-[18px]">Edit Profile</h1>
            <p className="text-white/60 text-[11px]">Update your personal info</p>
          </div>
        </div>
      </div>

      <div className="px-4 py-4 max-w-md mx-auto">
        {success && <div className="flash-success mb-4">✅ Profile updated successfully!</div>}
        {error && <div className="flash-error mb-4">{error}</div>}

        <form onSubmit={handleSave} className="space-y-4">
          <div className="app-card space-y-4">
            <div className="flex gap-3">
              <div className="flex-1">
                <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
                  First Name
                </label>
                <input
                  type="text"
                  value={firstName}
                  onChange={(e) => setFirstName(e.target.value)}
                  required
                  className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
                />
              </div>
              <div className="flex-1">
                <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
                  Last Name
                </label>
                <input
                  type="text"
                  value={lastName}
                  onChange={(e) => setLastName(e.target.value)}
                  required
                  className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
                />
              </div>
            </div>

            <div>
              <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
                Email (Read-only)
              </label>
              <input
                type="email"
                value={user?.email || ''}
                disabled
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-gray-100 text-gray-500 text-sm outline-none"
              />
            </div>

            <div>
              <label className="block text-[12px] font-bold text-[#6B7280] mb-1">
                Phone Number
              </label>
              <input
                type="tel"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                placeholder="+91 98765 43210"
                className="w-full px-4 py-3 rounded-xl border border-[#E5E7EB] bg-white text-sm outline-none focus:border-[#F0632E]"
              />
            </div>
          </div>

          <button type="submit" className="btn-primary" disabled={saving}>
            {saving ? 'Saving changes…' : 'Save Changes →'}
          </button>
        </form>
      </div>
    </div>
  );
}
