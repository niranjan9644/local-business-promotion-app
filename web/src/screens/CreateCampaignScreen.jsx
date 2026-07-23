import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowLeft, FlashOn } from 'lucide-react';
import { useAuth } from '../firebase';
import BottomNav from '../components/BottomNav';

const CreateCampaignScreen = () => {
  const navigate = useNavigate();
  const { role } = useAuth();
  const [selectedDiscountType, setSelectedDiscountType] = useState("Percentage");
  const [offerTitle, setOfferTitle] = useState("");
  const [description, setDescription] = useState("");
  const [discountValue, setDiscountValue] = useState("");
  const [buyCondition, setBuyCondition] = useState("");
  const [getCondition, setGetCondition] = useState("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    setLoading(true);
    // Simulate API call
    setTimeout(() => {
      setLoading(false);
      navigate('/dashboard');
    }, 1500);
  };

  return (
    <div className="flex flex-col min-h-screen bg-[#F9F7F2] max-w-md mx-auto shadow-2xl pb-20">
      <div className="p-6">
        <div className="flex items-center gap-4 mb-6">
          <button onClick={() => navigate(-1)} className="p-1">
            <ArrowLeft size={24} />
          </button>
          <h1 className="text-2xl font-black">Create an Offer</h1>
        </div>

        {/* Hero Banner */}
        <div className="bg-primary h-36 rounded-3xl flex flex-col items-center justify-center text-white mb-8 shadow-lg">
          <h2 className="text-2xl font-black">Boost Your Business</h2>
          <p className="text-white/80 text-sm">Attract more customers with deals</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="space-y-1">
            <label className="input-label">Offer Details</label>
            <input
              type="text"
              placeholder="e.g. 20% off all coffees"
              className="input-field"
              value={offerTitle}
              onChange={(e) => setOfferTitle(e.target.value)}
              required
            />
          </div>

          <div className="space-y-1">
            <label className="input-label">Description</label>
            <textarea
              placeholder="Get 20% off any large coffee Monday to Friday..."
              className="input-field h-24"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>

          <div className="space-y-1">
            <label className="input-label">Discount Type</label>
            <div className="flex gap-3">
              <TypePill
                text="% Percentage"
                isSelected={selectedDiscountType === "Percentage"}
                onClick={() => setSelectedDiscountType("Percentage")}
              />
              <TypePill
                text="₹ Fixed"
                isSelected={selectedDiscountType === "Fixed"}
                onClick={() => setSelectedDiscountType("Fixed")}
              />
              <TypePill
                text="BOGO"
                isSelected={selectedDiscountType === "BOGO"}
                onClick={() => setSelectedDiscountType("BOGO")}
              />
            </div>
          </div>

          {selectedDiscountType === "BOGO" ? (
            <div className="space-y-4">
              <div className="space-y-1">
                <label className="input-label">Buy Condition</label>
                <input
                  type="text"
                  placeholder="e.g., Buy 1 Large Pizza"
                  className="input-field"
                  value={buyCondition}
                  onChange={(e) => setBuyCondition(e.target.value)}
                />
              </div>
              <div className="space-y-1">
                <label className="input-label">Get Condition</label>
                <input
                  type="text"
                  placeholder="e.g., Get 1 Medium Free"
                  className="input-field"
                  value={getCondition}
                  onChange={(e) => setGetCondition(e.target.value)}
                />
              </div>
            </div>
          ) : (
            <div className="space-y-1">
              <label className="input-label">
                {selectedDiscountType === "Percentage" ? "Discount Value" : "Discount Amount"}
              </label>
              <input
                type="text"
                placeholder={selectedDiscountType === "Percentage" ? "20%" : "₹100"}
                className="input-field"
                value={discountValue}
                onChange={(e) => setDiscountValue(e.target.value)}
              />
            </div>
          )}

          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-1">
              <label className="input-label">Start Date</label>
              <input
                type="text"
                placeholder="07 May 2026"
                className="input-field text-sm"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
              />
            </div>
            <div className="space-y-1">
              <label className="input-label">End Date</label>
              <input
                type="text"
                placeholder="14 May 2026"
                className="input-field text-sm"
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
              />
            </div>
          </div>

          {/* Preview Card */}
          <div className="bg-primary/5 border border-primary/10 rounded-2xl p-4 mt-8">
            <div className="flex items-center gap-1 text-primary text-[10px] font-bold mb-2 uppercase tracking-tighter">
              <span className="w-3 h-3 flex items-center justify-center">⚡</span>
              Preview
            </div>
            <h4 className="font-bold text-lg">Brew & Bloom Coffee</h4>
            <p className="text-gray text-sm">
              {selectedDiscountType === "BOGO"
                ? "Buy 1 Get 1 Free"
                : `${discountValue || (selectedDiscountType === "Percentage" ? "20%" : "₹100")} off`}
              {' • Valid until '}
              {endDate || "14 May"}
            </p>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="btn-primary py-5 mt-6 flex items-center justify-center gap-2"
          >
            {loading ? (
              <div className="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
            ) : (
              <>Publish Offer <ArrowLeft size={18} className="rotate-180" /></>
            )}
          </button>
        </form>
      </div>
      <BottomNav role={role} />
    </div>
  );
};

const TypePill = ({ text, isSelected, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className={`flex-1 py-3 rounded-xl border text-sm font-bold transition-all ${
      isSelected
        ? "bg-white border-primary text-primary shadow-sm"
        : "bg-transparent border-gray/20 text-gray"
    }`}
  >
    {text}
  </button>
);

export default CreateCampaignScreen;
