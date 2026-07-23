import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './firebase';
import OnboardingScreen from './screens/OnboardingScreen';
import AuthScreen from './screens/AuthScreen';
import BusinessDashboard from './screens/BusinessDashboard';
import CustomerHome from './screens/CustomerHome';
import AnalyticsScreen from './screens/AnalyticsScreen';
import CreateCampaignScreen from './screens/CreateCampaignScreen';
import AppDirectoryScreen from './screens/AppDirectoryScreen';

function App() {
  const { currentUser, role, loading } = useAuth();

  if (loading) {
    return (
      <div className="flex justify-center items-center h-screen bg-local-boost-bg">
        <div className="text-primary text-xl font-bold">Loading Local Boost...</div>
      </div>
    );
  }

  return (
    <Router>
      <Routes>
        <Route
          path="/onboarding"
          element={!currentUser ? <OnboardingScreen /> : <Navigate to={role === 'business' ? "/dashboard" : "/home"} />}
        />
        <Route
          path="/auth" 
          element={!currentUser ? <AuthScreen /> : <Navigate to={role === 'business' ? "/dashboard" : "/home"} />} 
        />
        <Route 
          path="/dashboard" 
          element={currentUser && role === 'business' ? <BusinessDashboard /> : <Navigate to="/auth" />} 
        />
        <Route
          path="/analytics"
          element={currentUser && role === 'business' ? <AnalyticsScreen /> : <Navigate to="/auth" />}
        />
        <Route
          path="/create-campaign"
          element={currentUser && role === 'business' ? <CreateCampaignScreen /> : <Navigate to="/auth" />}
        />
        <Route
          path="/directory"
          element={currentUser ? <AppDirectoryScreen /> : <Navigate to="/auth" />}
        />
        <Route 
          path="/home" 
          element={currentUser && role === 'customer' ? <CustomerHome /> : <Navigate to="/auth" />} 
        />
        <Route 
          path="*" 
          element={<Navigate to={currentUser ? (role === 'business' ? "/dashboard" : "/home") : "/onboarding"} />}
        />
      </Routes>
    </Router>
  );
}

export default App;
