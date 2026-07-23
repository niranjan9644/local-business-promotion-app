import React from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { Home, Search, User, Grid, Plus, Zap } from 'lucide-react';

const BottomNav = ({ role }) => {
  const navigate = useNavigate();
  const location = useLocation();
  const currentPath = location.pathname;

  if (role === 'customer') {
    return (
      <div className="fixed bottom-0 left-0 right-0 max-w-md mx-auto h-24 bg-white border-t border-gray-100 flex justify-around items-center px-4 z-50">
        <NavItem
          icon={<Home size={24} />}
          label="Home"
          isActive={currentPath === '/home'}
          onClick={() => navigate('/home')}
        />
        <NavItem
          icon={<Search size={24} />}
          label="Explore"
          isActive={currentPath === '/explore'}
          onClick={() => navigate('/explore')}
        />

        {/* Boost Button */}
        <div className="relative -top-8 flex flex-col items-center">
          <button
            onClick={() => navigate('/create-campaign')}
            className="w-16 h-16 rounded-full bg-primary text-white shadow-lg flex flex-col items-center justify-center transition-transform hover:scale-105 active:scale-95"
          >
            <Zap size={20} fill="white" />
            <span className="text-[10px] font-bold mt-1">Boost</span>
          </button>
        </div>

        <NavItem
          icon={<User size={24} />}
          label="Profile"
          isActive={currentPath === '/profile'}
          onClick={() => navigate('/profile')}
        />
        <NavItem
          icon={<Grid size={24} />}
          label="More"
          isActive={currentPath === '/directory'}
          onClick={() => navigate('/directory')}
        />
      </div>
    );
  }

  // Business Owner Nav
  return (
    <div className="fixed bottom-0 left-0 right-0 max-w-md mx-auto h-20 bg-white border-t border-gray-100 flex justify-around items-center px-4 z-50 shadow-[0_-4px_6px_-1px_rgba(0,0,0,0.05)]">
      <NavItem
        icon={<Home size={24} />}
        label="Home"
        isActive={currentPath === '/dashboard'}
        onClick={() => navigate('/dashboard')}
      />
      <NavItem
        icon={<Search size={24} />}
        label="Explore"
        isActive={currentPath === '/explore'}
        onClick={() => navigate('/explore')}
      />

      <button
        onClick={() => navigate('/create-campaign')}
        className="w-14 h-14 rounded-2xl bg-primary text-white shadow-md flex items-center justify-center transition-transform hover:scale-105 active:scale-95"
      >
        <Plus size={28} strokeWidth={3} />
      </button>

      <NavItem
        icon={<User size={24} />}
        label="Profile"
        isActive={currentPath === '/profile'}
        onClick={() => navigate('/profile')}
      />
      <NavItem
        icon={<Grid size={24} />}
        label="More"
        isActive={currentPath === '/directory'}
        onClick={() => navigate('/directory')}
      />
    </div>
  );
};

const NavItem = ({ icon, label, isActive, onClick }) => (
  <button
    onClick={onClick}
    className={`flex flex-col items-center justify-center flex-1 py-2 transition-colors ${
      isActive ? 'text-primary' : 'text-gray/50 hover:text-gray'
    }`}
  >
    {icon}
    <span className={`text-[10px] font-bold mt-1 ${isActive ? '' : 'text-gray/50'}`}>
      {label}
    </span>
  </button>
);

export default BottomNav;
