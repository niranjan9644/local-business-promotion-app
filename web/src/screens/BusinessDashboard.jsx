import React, { useState, useEffect } from 'react';
import { db, auth, useAuth } from '../firebase';
import { collection, onSnapshot, doc, getDoc } from 'firebase/firestore';
import { TrendingUp, Users, Star, Megaphone, BarChart2, Plus, Bell } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import BottomNav from '../components/BottomNav';

function BusinessDashboard() {
  const { logout, currentUser, role } = useAuth();
  const navigate = useNavigate();
  const [businessName, setBusinessName] = useState("Loading...");
  const [inventoryCount, setInventoryCount] = useState(0);
  const [activeCampaign, setActiveCampaign] = useState(null);

  useEffect(() => {
    if (!currentUser) return;

    // Fetch Business Name
    getDoc(doc(db, "businesses", currentUser.uid)).then(docSnap => {
      if (docSnap.exists()) {
        setBusinessName(docSnap.data().name || "Business Center");
      }
    });

    // Real-time Inventory Count listener
    const unsubInv = onSnapshot(collection(db, `businesses/${currentUser.uid}/inventory`), (snapshot) => {
      setInventoryCount(snapshot.size);
    });

    // Real-time Campaigns listener
    const unsubCamp = onSnapshot(collection(db, `businesses/${currentUser.uid}/campaigns`), (snapshot) => {
      if (!snapshot.empty) {
        setActiveCampaign({
          id: snapshot.docs[0].id,
          ...snapshot.docs[0].data()
        });
      } else {
        setActiveCampaign(null);
      }
    });

    return () => {
      unsubInv();
      unsubCamp();
    };
  }, [currentUser]);

  return (
    <div className="min-h-screen bg-local-boost-bg pb-24">
      {/* Top Bar */}
      <div className="bg-white px-6 py-4 flex justify-between items-center shadow-sm">
        <div>
          <p className="text-xs font-bold text-black tracking-wider uppercase mb-1">Business Center</p>
          <h1 className="text-xl font-black text-blue">{businessName}</h1>
        </div>
        <div className="flex gap-3">
          <button className="w-10 h-10 rounded-full flex items-center justify-center text-blue bg-blue-light hover:bg-blue-200 transition-colors">
            <Bell size={20} />
          </button>
          <button 
            onClick={logout}
            className="w-10 h-10 rounded-full bg-orange-light text-primary font-bold flex items-center justify-center hover:bg-orange-200 transition-colors"
          >
            BM
          </button>
        </div>
      </div>

      <div className="p-6 max-w-lg mx-auto space-y-6">
        
        {/* Stats Grid */}
        <div className="grid grid-cols-2 gap-4">
          <StatCard title="Monthly Sales" value="$4,250" percentage="+12%" icon={<TrendingUp size={18}/>} color="#4CAF50" />
          <StatCard title="New Leads" value="128" percentage="+5%" icon={<Users size={18}/>} color="var(--primary-blue)" />
          <StatCard title="Inventory Items" value={inventoryCount.toString()} percentage="Syncing" icon={<Users size={18}/>} color="var(--local-boost-orange)" />
          <StatCard title="Avg Rating" value="4.8" percentage="+0.2" icon={<Star size={18}/>} color="#FFC107" />
        </div>

        {/* Quick Actions */}
        <div>
          <h3 className="text-xs font-bold text-black tracking-widest uppercase mb-4">Quick Actions</h3>
          <div className="flex justify-between gap-4">
            <QuickAction title="Boost Ad" icon={<Megaphone size={24}/>} color="var(--local-boost-orange)" bgColor="var(--local-boost-bg)" onClick={() => navigate('/create-campaign')} />
            <QuickAction title="Analytics" icon={<BarChart2 size={24}/>} color="var(--primary-blue)" bgColor="var(--local-boost-bg)" onClick={() => navigate('/analytics')} />
            <QuickAction title="Add Item" icon={<Plus size={24}/>} color="#4CAF50" bgColor="#E8F5E9" onClick={() => {}} />
          </div>
        </div>

        {/* Active Campaign */}
        {activeCampaign && (
          <div>
            <h3 className="text-lg font-bold text-black mb-3">Active Campaign</h3>
            <div className="bg-blue rounded-2xl p-5 text-white shadow-md">
              <div className="flex items-center gap-2 mb-3">
                <div className="w-2 h-2 rounded-full bg-green-400 animate-pulse"></div>
                <span className="text-xs font-bold uppercase tracking-wider">Active</span>
              </div>
              <h4 className="text-xl font-bold mb-4">{activeCampaign.title || "Summer Promo"}</h4>
              <div className="flex justify-between text-sm text-blue-100">
                <span>Reach: {activeCampaign.reach || "1,204 views"}</span>
                <span>{activeCampaign.daysLeft || "5 days left"}</span>
              </div>
            </div>
          </div>
        )}

        {/* Recent Reviews */}
        <div>
          <div className="flex justify-between items-center mb-3">
            <h3 className="text-lg font-bold text-black">Recent Reviews</h3>
            <button className="text-blue text-sm font-bold">See All</button>
          </div>
          <div className="bg-white rounded-2xl p-4 flex gap-4 shadow-sm">
            <div className="w-10 h-10 rounded-full bg-gray-100 flex items-center justify-center font-bold text-gray-600">
              S
            </div>
            <div className="flex-1">
              <div className="flex justify-between items-center mb-1">
                <h4 className="font-bold text-sm text-black">Sarah Jenkins</h4>
                <div className="flex text-yellow-400">
                  <Star size={12} fill="currentColor" stroke="none" />
                  <Star size={12} fill="currentColor" stroke="none" />
                  <Star size={12} fill="currentColor" stroke="none" />
                  <Star size={12} fill="currentColor" stroke="none" />
                  <Star size={12} fill="currentColor" stroke="none" />
                </div>
              </div>
              <p className="text-black text-sm">Amazing service and great prices! Will definitely be coming back here again.</p>
            </div>
          </div>
        </div>

      </div>
      <BottomNav role={role} />
    </div>
  );
}

function StatCard({ title, value, percentage, icon, color }) {
  return (
    <div className="bg-white p-4 rounded-2xl shadow-sm hover:shadow-md transition-shadow">
      <div className="flex justify-between items-start mb-3">
        <div className="w-8 h-8 rounded-lg flex items-center justify-center" style={{ backgroundColor: `${color}1A`, color: color }}>
          {icon}
        </div>
        <span className="text-xs font-bold" style={{ color: color }}>{percentage}</span>
      </div>
      <h3 className="text-2xl font-black text-black mb-1">{value}</h3>
      <p className="text-xs font-medium text-black">{title}</p>
    </div>
  );
}

function QuickAction({ title, icon, color, bgColor, onClick }) {
  return (
    <button onClick={onClick} className="flex-1 flex flex-col items-center gap-2 group">
      <div className="w-14 h-14 rounded-2xl flex items-center justify-center transition-transform group-hover:-translate-y-1" style={{ backgroundColor: bgColor, color: color }}>
        {icon}
      </div>
      <span className="text-xs font-semibold text-black">{title}</span>
    </button>
  );
}

export default BusinessDashboard;
