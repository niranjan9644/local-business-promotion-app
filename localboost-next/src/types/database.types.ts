export interface Profile {
  id: string;
  full_name: string;
  avatar_url: string;
  role: 'customer' | 'business_owner' | 'admin';
  city: string;
  created_at: string;
}

export interface Business {
  id: string;
  owner_id: string | null;
  name: string;
  category: string | null;
  description: string | null;
  address: string | null;
  city: string | null;
  phone: string | null;
  email: string | null;
  website: string | null;
  logo_url: string | null;
  cover_image_url: string | null;
  is_verified: boolean;
  is_active: boolean;
  rating: number;
  total_reviews: number;
  created_at: string;
}

export interface Promotion {
  id: string;
  business_id: string;
  title: string;
  description: string | null;
  discount_percent: number | null;
  promo_code: string | null;
  start_date: string | null;
  end_date: string | null;
  image_url: string | null;
  is_active: boolean;
  views: number;
  created_at: string;
}

export interface Review {
  id: string;
  business_id: string;
  user_id: string | null;
  rating: number;
  comment: string | null;
  created_at: string;
  profiles?: {
    full_name: string | null;
    avatar_url: string | null;
  } | null;
}

export interface SavedBusiness {
  id: string;
  user_id: string;
  business_id: string;
  created_at: string;
  businesses?: Business;
}
