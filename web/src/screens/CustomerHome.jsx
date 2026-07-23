import React, { useState, useEffect } from 'react';
import { db, auth, useAuth } from '../firebase';
import { collectionGroup, onSnapshot } from 'firebase/firestore';
import { Search, MapPin } from 'lucide-react';
import BottomNav from '../components/BottomNav';

function CustomerHome() {
  const { logout, role } = useAuth();
  const [offers, setOffers] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Listen to all campaigns across all businesses (real-time!)
    const unsubscribe = onSnapshot(collectionGroup(db, 'campaigns'), (snapshot) => {
      const activeOffers = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
      setOffers(activeOffers);
      setLoading(false);
    });

    return () => unsubscribe();
  }, []);

  const categories = ["All", "🍕 Food", "✂️ Services", "🛒 Shops", "☕ Cafes"];

  return (
    <div className="min-h-screen bg-local-boost-bg pb-24">
      <div className="p-6 max-w-lg mx-auto">
        <div className="flex justify-between items-center mb-6">
          <h1 className="text-3xl font-black">
            <span style={{ color: 'black' }}>Local</span>
            <span style={{ color: 'var(--local-boost-orange)' }}>|</span>
            <span style={{ color: 'black' }}>Boost</span>
          </h1>
          <button 
            onClick={logout}
            className="w-10 h-10 bg-orange rounded-xl text-white font-bold flex items-center justify-center"
          >
            JM
          </button>
        </div>

        <p className="text-black text-base mb-1">Good morning, John 👋</p>
        <h2 className="text-4xl font-black leading-tight mb-6">
          Find local gems<br/>nearby
        </h2>

        {/* Search */}
        <div className="relative mb-6">
          <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
            <Search className="h-5 w-5 text-light-gray" />
          </div>
          <input
            type="text"
            className="w-full pl-10 pr-3 py-3 border border-gray-200 rounded-xl focus:outline-none focus:border-orange-500 shadow-sm"
            placeholder="Search businesses, offers..."
          />
        </div>

        {/* Categories */}
        <div className="flex overflow-x-auto gap-3 pb-2 mb-8 hide-scrollbar">
          {categories.map((cat, index) => (
            <button
              key={index}
              className={`whitespace-nowrap px-4 py-2 rounded-xl font-bold text-sm transition-colors ${
                index === 0 ? 'bg-orange text-white' : 'bg-white text-black shadow-sm'
              }`}
            >
              {cat}
            </button>
          ))}
        </div>

        {/* Featured Offers */}
        <div className="flex justify-between items-center mb-4">
          <h3 className="text-xl font-bold text-black">Featured Offers</h3>
          <button className="text-primary text-sm font-bold">See all &rarr;</button>
        </div>

        <div className="flex overflow-x-auto gap-4 pb-4 hide-scrollbar">
          {loading ? (
            <div className="w-full text-center py-8 text-primary font-bold">Loading offers...</div>
          ) : offers.length === 0 ? (
            <div className="w-full text-center py-8 text-gray font-medium">No offers nearby.</div>
          ) : (
            offers.map((offer) => (
              <div key={offer.id} className="min-w-[220px] bg-white rounded-2xl shadow-sm overflow-hidden flex-shrink-0 cursor-pointer hover:shadow-md transition-shadow">
                <div className="h-32 bg-[#FFF3E0] flex items-center justify-center text-5xl">
                  🔥
                </div>
                <div className="p-4">
                  <h4 className="font-bold text-black text-lg">{offer.title}</h4>
                  <p className="text-black text-sm mb-2">{offer.description}</p>
                  <span className="inline-block bg-orange-light text-primary text-xs font-bold px-2 py-1 rounded-md">
                    {offer.discount || 'HOT'}
                  </span>
                </div>
              </div>
            ))
          )}
        </div>

        {/* Nearby */}
        <div className="flex justify-between items-center mt-8 mb-4">
          <h3 className="text-xl font-bold text-black">Nearby</h3>
          <button className="text-primary text-sm font-bold flex items-center gap-1">
            <MapPin size={16} /> Map view
          </button>
        </div>

        <div className="bg-white rounded-2xl shadow-sm overflow-hidden mb-4 p-4 flex items-center gap-4 cursor-pointer hover:shadow-md transition-shadow">
          <div className="w-14 h-14 bg-orange-light rounded-xl flex items-center justify-center text-2xl">
            🍕
          </div>
          <div className="flex-1">
            <h4 className="font-bold text-black text-lg">Luigi's Pizza</h4>
            <p className="text-black text-sm">Best pizza in town</p>
          </div>
          <div className="text-right">
            <div className="text-primary font-bold text-sm">★ 4.8</div>
            <div className="text-black text-xs mt-1">Open now</div>
          </div>
        </div>

      </div>

      <BottomNav role={role} />
    </div>
  );
}

export default CustomerHome;
