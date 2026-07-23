import type { Metadata } from 'next';
import { Inter } from 'next/font/google';
import './globals.css';
import Navbar from '@/components/Navbar';
import { Providers } from '@/components/Providers';

const inter = Inter({ subsets: ['latin'] });

export const metadata: Metadata = {
  title: 'LocalBoost — Discover · Support · Grow Local',
  description: 'The community shopping platform linking users to verified local stores, promotions, and reviews.',
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en" className="h-full scroll-smooth">
      <body className={`${inter.className} min-h-full flex flex-col bg-slate-50 text-slate-900 antialiased`}>
        <Providers>
          <Navbar />
          <main className="flex-grow pt-20">
            {children}
          </main>
          
          <footer className="bg-slate-900 text-slate-400 py-12 border-t border-slate-800">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center space-y-4">
              <div className="flex justify-center items-center gap-2">
                <div className="w-8 h-8 bg-[#FF6B35] rounded-lg flex items-center justify-center text-white font-extrabold">L</div>
                <span className="font-bold text-white text-lg">LocalBoost</span>
              </div>
              <p className="text-sm">
                &copy; {new Date().getFullYear()} LocalBoost. All rights reserved. Connecting local merchants with their surrounding communities.
              </p>
              <div className="flex justify-center gap-6 text-sm">
                <a href="#" className="hover:text-white transition-colors">Privacy Policy</a>
                <a href="#" className="hover:text-white transition-colors">Terms of Service</a>
                <a href="#" className="hover:text-white transition-colors">Developer Portal</a>
              </div>
            </div>
          </footer>
        </Providers>
      </body>
    </html>
  );
}
