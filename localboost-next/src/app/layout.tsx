import type { Metadata, Viewport } from 'next';
import './globals.css';
import { Providers } from '@/components/Providers';

export const metadata: Metadata = {
  title: 'LocalBoost — Discover Flash Deals Near You',
  description: 'Find exclusive discounts from local businesses within walking distance. Real-time hyperlocal deals, loyalty rewards, and GPS-powered discovery.',
  keywords: 'local deals, flash deals, nearby businesses, local shops, discount coupons, hyperlocal',
  openGraph: {
    title: 'LocalBoost — Hyperlocal Flash Deals',
    description: 'Discover local businesses and claim exclusive flash deals near you.',
    type: 'website',
  },
};

export const viewport: Viewport = {
  width: 'device-width',
  initialScale: 1,
  maximumScale: 1,
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" className="h-full">
      <body className="min-h-full bg-[#FBF7F0]">
        <Providers>
          {children}
        </Providers>
      </body>
    </html>
  );
}
