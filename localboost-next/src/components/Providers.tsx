'use client';

import React, { createContext, useContext, useState } from 'react';
import { AuthProvider } from '@/context/AuthContext';

interface ToastContextType {
  showToast: (message: string, type?: 'success' | 'error' | 'info') => void;
}

const ToastContext = createContext<ToastContextType>({
  showToast: () => {},
});

export const useToast = () => useContext(ToastContext);

export const Providers = ({ children }: { children: React.ReactNode }) => {
  const [toast, setToast] = useState<{ message: string; type: 'success' | 'error' | 'info' } | null>(null);

  const showToast = (message: string, type: 'success' | 'error' | 'info' = 'success') => {
    setToast({ message, type });
    setTimeout(() => {
      setToast(null);
    }, 3000);
  };

  return (
    <ToastContext.Provider value={{ showToast }}>
      <AuthProvider>
        {children}
        
        {/* Toast popup markup */}
        {toast && (
          <div className="fixed bottom-5 right-5 z-[9999] animate-bounce">
            <div className={`px-6 py-4 rounded-xl shadow-2xl text-white font-semibold flex items-center gap-3 transition-all duration-300 ${
              toast.type === 'success' ? 'bg-emerald-600' :
              toast.type === 'error' ? 'bg-rose-600' :
              'bg-slate-800'
            }`}>
              <span>
                {toast.type === 'success' ? '✓' : toast.type === 'error' ? '✗' : 'ℹ'}
              </span>
              <span>{toast.message}</span>
            </div>
          </div>
        )}
      </AuthProvider>
    </ToastContext.Provider>
  );
};
