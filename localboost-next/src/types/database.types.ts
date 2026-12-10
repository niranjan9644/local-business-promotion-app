// Types for Firestore collections — mirrors Android app data model

export interface UserProfile {
  uid: string;
  email: string;
  firstName: string;
  lastName: string;
  username: string;
  phone: string;
  role: 'customer' | 'business_owner' | 'admin';
  photoURL?: string;
  loyaltyPoints: number;
  dealsUsed: number;
  totalSaved: number;
  reviewsCount: number;
  location?: {
    lat: number;
    lng: number;
    address: string;
  };
  createdAt?: any;
}

export interface Business {
  id: string;
  name: string;
  category: string;
  address: string;
  locality?: string;
  city?: string;
  lat: number;
  lng: number;
  latitude?: number;
  longitude?: number;
  geohash?: string;
  emoji?: string;
  categoryEmoji?: string;
  description?: string;
  phone?: string;
  website?: string;
  hours?: Record<string, string>;
  rating?: number;
  reviewCount?: number;
  isActive?: boolean;
  ownerId?: string;
  createdAt?: any;
}

export interface Offer {
  id: string;
  title: string;
  discountText: string;
  discount: number;
  description?: string;
  termsAndConditions?: string;
  minPurchase?: number;
  imageEmoji?: string;
  category: string;
  businessId: string;
  businessName: string;
  expiresAt: any; // Firestore Timestamp
  isActive?: boolean;
  createdAt?: any;
}

export interface Redemption {
  id: string;
  offerId: string;
  userId: string;
  businessId: string;
  businessName?: string;
  discount?: number;
  claimedAt: any;
  status: 'claimed' | 'redeemed' | 'expired';
}

export interface Review {
  id: string;
  businessId: string;
  authorUid: string;
  authorName: string;
  rating: number;
  text: string;
  createdAt?: any;
}

export interface AnalyticsEvent {
  id: string;
  businessId: string;
  type: 'view' | 'click' | 'claim';
  userId?: string;
  createdAt?: any;
}

export interface Notification {
  id: string;
  title: string;
  body: string;
  type: 'deal' | 'redemption' | 'loyalty' | 'system';
  read: boolean;
  createdAt?: any;
}
