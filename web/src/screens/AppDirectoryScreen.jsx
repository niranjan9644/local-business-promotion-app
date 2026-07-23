import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ArrowLeft, Search, CreditCard, Gift, History, UserPlus,
  Rss, BookOpen, Calendar, MessageSquare, Heart,
  Package, Users, Megaphone, ShieldCheck, BookMarked,
  BadgeCheck, Receipt, TrendingUp, Sparkles, Accessibility,
  ShoppingCart, Landmark, Wallet, QrCode, HelpCircle,
  MessageCircle, AlertCircle, Settings, ChevronRight
} from 'lucide-react';
import { useAuth } from '../firebase';
import BottomNav from '../components/BottomNav';

const AppDirectoryScreen = () => {
  const navigate = useNavigate();
  const { role } = useAuth();
  const [searchQuery, setSearchQuery] = useState("");

  const sections = [
    {
      title: "LOYALTY & REWARDS",
      items: [
        { name: "Loyalty Cards", icon: <CreditCard className="text-primary" size={20} /> },
        { name: "Rewards Catalog", icon: <Gift className="text-primary" size={20} /> },
        { name: "Point History", icon: <History className="text-primary" size={20} /> },
        { name: "Referral Program", icon: <UserPlus className="text-primary" size={20} /> },
      ]
    },
    {
      title: "COMMUNITY",
      items: [
        { name: "Community Feed", icon: <Rss className="text-primary" size={20} /> },
        { name: "Business Stories", icon: <BookOpen className="text-primary" size={20} /> },
        { name: "Local Events", icon: <Calendar className="text-primary" size={20} /> },
        { name: "Discussion Forum", icon: <MessageSquare className="text-primary" size={20} /> },
        { name: "Followed Businesses", icon: <Heart className="text-primary" size={20} /> },
      ]
    },
    {
      title: "BUSINESS MANAGEMENT",
      items: [
        { name: "Inventory", icon: <Package className="text-primary" size={20} /> },
        { name: "Customer Database", icon: <Users className="text-primary" size={20} /> },
        { name: "Promotional Tool", icon: <Megaphone className="text-primary" size={20} /> },
        { name: "Business Verification", icon: <ShieldCheck className="text-primary" size={20} /> },
        { name: "Booking Management", icon: <BookMarked className="text-primary" size={20} /> },
        { name: "Staff Management", icon: <BadgeCheck className="text-primary" size={20} /> },
        { name: "Billing & Invoices", icon: <Receipt className="text-primary" size={20} /> },
        { name: "Growth Tips", icon: <TrendingUp className="text-primary" size={20} /> },
      ]
    },
    {
      title: "SHOPPING & TOOLS",
      items: [
        { name: "Digital Gift Cards", icon: <Gift className="text-primary" size={20} /> },
        { name: "Cart", icon: <ShoppingCart className="text-primary" size={20} /> },
        { name: "Order History", icon: <Landmark className="text-primary" size={20} /> },
        { name: "Payment Methods", icon: <Wallet className="text-primary" size={20} /> },
        { name: "QR Scanner", icon: <QrCode className="text-primary" size={20} /> },
      ]
    },
    {
      title: "SUPPORT & SETTINGS",
      items: [
        { name: "Help Center", icon: <HelpCircle className="text-primary" size={20} /> },
        { name: "Live Chat", icon: <MessageCircle className="text-primary" size={20} /> },
        { name: "Report Issue", icon: <AlertCircle className="text-primary" size={20} /> },
        { name: "User Preferences", icon: <Settings className="text-primary" size={20} /> },
        { name: "AI Discovery", icon: <Sparkles className="text-primary" size={20} /> },
        { name: "Accessibility", icon: <Accessibility className="text-primary" size={20} /> },
      ]
    }
  ];

  const filteredSections = sections.map(section => ({
    ...section,
    items: section.items.filter(item =>
      item.name.toLowerCase().includes(searchQuery.toLowerCase())
    )
  })).filter(section => section.items.length > 0);

  return (
    <div className="flex flex-col min-h-screen bg-[#F9F7F2] max-w-md mx-auto shadow-2xl pb-24">
      {/* Header */}
      <div className="bg-white p-4 flex items-center gap-4 border-b">
        <button onClick={() => navigate(-1)} className="p-1 text-primary">
          <ArrowLeft size={24} />
        </button>
        <h1 className="text-xl font-black text-blue">App Directory</h1>
      </div>

      <div className="p-4 space-y-4">
        {/* Search */}
        <div className="relative">
          <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
            <Search className="h-5 w-5 text-primary" />
          </div>
          <input
            type="text"
            className="w-full pl-10 pr-3 py-3 bg-white border-none rounded-xl focus:outline-none focus:ring-2 focus:ring-primary/20 shadow-sm"
            placeholder="Search services..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </div>

        {filteredSections.map((section, idx) => (
          <div key={idx} className="space-y-2">
            <h3 className="text-[11px] font-bold text-primary/70 tracking-[0.1em] px-1 mt-6 uppercase">
              {section.title}
            </h3>
            <div className="space-y-2">
              {section.items.map((item, itemIdx) => (
                <div
                  key={itemIdx}
                  className="card flex items-center justify-between py-4 cursor-pointer"
                  onClick={() => {/* Navigate if route exists */}}
                >
                  <div className="flex items-center gap-4">
                    <div className="w-10 h-10 rounded-lg bg-primary/10 flex items-center justify-center">
                      {item.icon}
                    </div>
                    <span className="font-medium text-black/80">{item.name}</span>
                  </div>
                  <ChevronRight size={18} className="text-gray/30" />
                </div>
              ))}
            </div>
          </div>
        ))}
      </div>
      <BottomNav role={role} />
    </div>
  );
};

export default AppDirectoryScreen;
