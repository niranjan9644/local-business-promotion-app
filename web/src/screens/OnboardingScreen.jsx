import React from 'react';
import { useNavigate } from 'react-router-dom';
import { MapPin, Zap, Users, ArrowRight } from 'lucide-react';

const OnboardingScreen = () => {
  const navigate = useNavigate();

  const features = [
    {
      icon: <MapPin className="text-primary w-6 h-6" />,
      title: "Discover Nearby",
      description: "Find local shops, cafes & services within your neighbourhood instantly using live maps."
    },
    {
      icon: <Zap className="text-primary w-6 h-6" />,
      title: "Exclusive Deals",
      description: "Get real-time offers and promotions from boosted businesses near you every day."
    },
    {
      icon: <Users className="text-primary w-6 h-6" />,
      title: "Support Local",
      description: "Help small businesses thrive by discovering, reviewing and sharing their listings."
    }
  ];

  return (
    <div className="flex flex-col min-h-screen bg-white max-w-md mx-auto shadow-2xl overflow-hidden">
      {/* Logo Section */}
      <div className="flex-1 bg-[#141414] flex flex-col items-center justify-center p-8">
        <div className="text-white text-5xl font-black flex items-center">
          <span>Local</span>
          <span className="text-primary mx-1">|</span>
          <span>Boost</span>
        </div>
        <p className="text-white/70 text-xs font-medium tracking-[0.2em] mt-4 uppercase">
          Discover · Support · Grow Local
        </p>
      </div>

      {/* Features Section */}
      <div className="flex-[2] flex flex-col justify-between p-8">
        <div className="space-y-8">
          {features.map((feature, index) => (
            <div key={index} className="flex gap-5">
              <div className="w-12 h-12 rounded-full bg-orange-light flex items-center justify-center flex-shrink-0">
                {feature.icon}
              </div>
              <div className="flex flex-col">
                <h3 className="text-lg font-bold text-black">{feature.title}</h3>
                <p className="text-sm text-gray leading-relaxed mt-1">
                  {feature.description}
                </p>
              </div>
            </div>
          ))}
        </div>

        <div className="flex flex-col items-center mt-8">
          {/* Pagination Dots */}
          <div className="flex gap-2 mb-8 items-center">
            <div className="w-6 h-2 rounded-full bg-primary"></div>
            <div className="w-2 h-2 rounded-full bg-gray/20"></div>
            <div className="w-2 h-2 rounded-full bg-gray/20"></div>
          </div>

          {/* Get Started Button */}
          <button
            onClick={() => navigate('/auth')}
            className="btn-primary flex items-center justify-center gap-2 py-5"
          >
            Get Started
            <ArrowRight size={20} />
          </button>

          <p className="mt-4 text-sm text-gray">
            Already have an account? {' '}
            <button
              onClick={() => navigate('/auth')}
              className="text-primary font-bold hover:underline"
            >
              Sign in
            </button>
          </p>
        </div>
      </div>
    </div>
  );
};

export default OnboardingScreen;
