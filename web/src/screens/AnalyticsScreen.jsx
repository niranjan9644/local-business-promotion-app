import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowLeft, Filter, Eye, MousePointerClick, ChevronRight } from 'lucide-react';
import { useAuth } from '../firebase';
import BottomNav from '../components/BottomNav';

const AnalyticsScreen = () => {
  const navigate = useNavigate();
  const { role } = useAuth();
  const [loading, setLoading] = useState(true);
  const [data, setData] = useState(null);

  useEffect(() => {
    // Simulate fetching data
    setTimeout(() => {
      setData({
        totalViews: "5.4k",
        totalClicks: "1.1k",
        topCampaigns: [
          { name: "Summer Sale", clicks: "850 clicks" },
          { name: "Weekend Pizza", "clicks": "420 clicks" },
          { name: "Coffee Morning", "clicks": "310 clicks" }
        ]
      });
      setLoading(false);
    }, 1000);
  }, []);

  if (loading) {
    return (
      <div className="flex justify-center items-center h-screen bg-[#F9F7F2]">
        <div className="w-12 h-12 border-4 border-primary border-t-transparent rounded-full animate-spin"></div>
      </div>
    );
  }

  return (
    <div className="flex flex-col min-h-screen bg-[#F9F7F2] max-w-md mx-auto shadow-2xl pb-20">
      {/* Header */}
      <div className="bg-white p-4 flex items-center justify-between border-b">
        <div className="flex items-center gap-4">
          <button onClick={() => navigate(-1)} className="p-1">
            <ArrowLeft size={24} />
          </button>
          <h1 className="text-xl font-black">Analytics</h1>
        </div>
        <button className="p-1">
          <Filter size={24} />
        </button>
      </div>

      <div className="p-4 space-y-6">
        <h2 className="text-lg font-bold">Overview Performance</h2>

        {/* Graph Placeholder */}
        <div className="card h-48 flex items-end justify-between gap-1 p-6 overflow-hidden">
          {[40, 60, 45, 90, 70, 100, 80].map((h, i) => (
            <div
              key={i}
              className="w-full bg-primary rounded-t-sm transition-all duration-500"
              style={{ height: `${h}%`, opacity: 0.1 + (h/100) }}
            ></div>
          ))}
        </div>

        {/* Stat Cards */}
        <div className="grid grid-cols-2 gap-3">
          <StatCard title="Total Views" value={data.totalViews} icon={<Eye className="text-primary" size={24} />} />
          <StatCard title="Total Clicks" value={data.totalClicks} icon={<MousePointerClick className="text-primary" size={24} />} />
        </div>

        <h2 className="text-lg font-bold">Top Performing Campaigns</h2>

        <div className="space-y-3">
          {data.topCampaigns.map((campaign, index) => (
            <div key={index} className="card flex justify-between items-center py-4">
              <span className="font-semibold">{campaign.name}</span>
              <span className="text-primary font-bold">{campaign.clicks}</span>
            </div>
          ))}
        </div>
      </div>
      <BottomNav role={role} />
    </div>
  );
};

const StatCard = ({ title, value, icon }) => (
  <div className="card flex flex-col gap-2">
    <div className="w-10 h-10 rounded-lg bg-orange-light flex items-center justify-center">
      {icon}
    </div>
    <div className="mt-1">
      <div className="text-2xl font-black">{value}</div>
      <div className="text-xs text-gray font-medium uppercase tracking-wider">{title}</div>
    </div>
  </div>
);

export default AnalyticsScreen;
