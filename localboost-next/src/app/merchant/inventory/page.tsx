'use client';

import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import {
  collection,
  getDocs,
  addDoc,
  deleteDoc,
  doc,
  serverTimestamp,
} from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

interface InventoryItem {
  id: string;
  name: string;
  price: number;
  quantity: number;
  inStock: boolean;
}

export default function MerchantInventoryPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();
  const [items, setItems] = useState<InventoryItem[]>([]);
  const [loading, setLoading] = useState(true);

  const [name, setName] = useState('');
  const [price, setPrice] = useState('');
  const [quantity, setQuantity] = useState('10');
  const [saving, setSaving] = useState(false);

  const loadItems = async (uid: string) => {
    setLoading(true);
    try {
      const snap = await getDocs(collection(db, 'businesses', uid, 'inventory'));
      setItems(snap.docs.map((d) => ({ id: d.id, ...(d.data() as any) })));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      router.push('/auth/login');
      return;
    }
    loadItems(user.uid);
  }, [user, authLoading, router]);

  const handleAdd = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user || !name.trim()) return;
    setSaving(true);
    try {
      const qty = parseInt(quantity || '0', 10);
      await addDoc(collection(db, 'businesses', user.uid, 'inventory'), {
        businessId: user.uid,
        name: name.trim(),
        price: parseFloat(price || '0'),
        quantity: qty,
        inStock: qty > 0,
        updatedAt: serverTimestamp(),
      });
      setName('');
      setPrice('');
      setQuantity('10');
      await loadItems(user.uid);
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id: string) => {
    if (!user) return;
    await deleteDoc(doc(db, 'businesses', user.uid, 'inventory', id));
    setItems((prev) => prev.filter((item) => item.id !== id));
  };

  return (
    <div className="min-h-screen bg-[#FBF7F0] page-with-bottom-nav">
      <Navbar />
      <div className="navy-header px-5 py-6">
        <div className="max-w-2xl mx-auto flex items-center gap-3">
          <button
            onClick={() => router.back()}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <div>
            <h1 className="text-white font-black text-[18px]">Inventory &amp; Catalog</h1>
            <p className="text-white/60 text-[11px]">
              /businesses/{user?.uid}/inventory subcollection
            </p>
          </div>
        </div>
      </div>

      <div className="max-w-2xl mx-auto px-4 py-5 space-y-5">
        <form onSubmit={handleAdd} className="app-card space-y-3">
          <h2 className="font-black text-sm text-[#111827]">+ Add Inventory Item</h2>
          <input
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="Item name (e.g. Cold Brew Bottle)"
            required
            className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
          />
          <div className="grid grid-cols-2 gap-3">
            <input
              type="number"
              value={price}
              onChange={(e) => setPrice(e.target.value)}
              placeholder="Price (₹)"
              required
              min={0}
              className="px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
            />
            <input
              type="number"
              value={quantity}
              onChange={(e) => setQuantity(e.target.value)}
              placeholder="Quantity"
              required
              min={0}
              className="px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
            />
          </div>
          <button type="submit" disabled={saving} className="btn-primary">
            {saving ? 'Adding…' : 'Add to Inventory'}
          </button>
        </form>

        <div className="space-y-3">
          {loading ? (
            <div className="app-card">
              <div className="skeleton h-12 w-full" />
            </div>
          ) : items.length === 0 ? (
            <div className="app-card text-center py-8">
              <p className="text-sm text-[#6B7280]">No inventory items added yet.</p>
            </div>
          ) : (
            items.map((item) => (
              <div key={item.id} className="app-card flex items-center justify-between gap-3">
                <div>
                  <p className="font-black text-sm text-[#111827]">{item.name}</p>
                  <p className="text-xs text-[#6B7280]">
                    ₹{item.price} · Qty: {item.quantity}
                  </p>
                </div>
                <button
                  onClick={() => handleDelete(item.id)}
                  className="px-3 py-1.5 rounded-lg bg-red-50 text-xs font-bold text-[#EF4444]"
                >
                  Remove
                </button>
              </div>
            ))
          )}
        </div>
      </div>

      <BottomNav />
    </div>
  );
}
