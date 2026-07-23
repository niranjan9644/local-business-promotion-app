-- Supabase Migration File: localboost_schema.sql
-- Create Tables, Triggers, Functions, and Enable RLS

-- 1. Profiles Table
CREATE TABLE public.profiles (
  id uuid REFERENCES auth.users(id) ON DELETE CASCADE PRIMARY KEY,
  full_name text,
  avatar_url text,
  role text DEFAULT 'customer' CHECK (role IN ('customer', 'business_owner', 'admin')),
  city text,
  created_at timestamptz DEFAULT now()
);

-- 2. Businesses Table
CREATE TABLE public.businesses (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id uuid REFERENCES auth.users(id) ON DELETE SET NULL,
  name text NOT NULL,
  category text,
  description text,
  address text,
  city text,
  phone text,
  email text,
  website text,
  logo_url text,
  cover_image_url text,
  is_verified boolean DEFAULT false,
  is_active boolean DEFAULT true,
  rating numeric(2,1) DEFAULT 0.0,
  total_reviews int DEFAULT 0,
  created_at timestamptz DEFAULT now()
);

-- 3. Promotions Table
CREATE TABLE public.promotions (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  business_id uuid REFERENCES public.businesses(id) ON DELETE CASCADE,
  title text NOT NULL,
  description text,
  discount_percent int,
  promo_code text,
  start_date date,
  end_date date,
  image_url text,
  is_active boolean DEFAULT true,
  views int DEFAULT 0,
  created_at timestamptz DEFAULT now()
);

-- 4. Reviews Table
CREATE TABLE public.reviews (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  business_id uuid REFERENCES public.businesses(id) ON DELETE CASCADE,
  user_id uuid REFERENCES auth.users(id) ON DELETE SET NULL,
  rating int CHECK (rating BETWEEN 1 AND 5),
  comment text,
  created_at timestamptz DEFAULT now()
);

-- 5. Saved Businesses Table (Join Table)
CREATE TABLE public.saved_businesses (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid REFERENCES auth.users(id) ON DELETE CASCADE,
  business_id uuid REFERENCES public.businesses(id) ON DELETE CASCADE,
  created_at timestamptz DEFAULT now(),
  UNIQUE(user_id, business_id)
);

-- Enable RLS on all tables
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.businesses ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.promotions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.reviews ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.saved_businesses ENABLE ROW LEVEL SECURITY;

-- RLS Policies

-- Profiles
CREATE POLICY "Public Profiles are readable by everyone" ON public.profiles
  FOR SELECT USING (true);

CREATE POLICY "Users can update their own profile" ON public.profiles
  FOR UPDATE USING (auth.uid() = id);

-- Businesses
CREATE POLICY "Businesses are readable by everyone" ON public.businesses
  FOR SELECT USING (true);

CREATE POLICY "Authenticated users can insert businesses" ON public.businesses
  FOR INSERT WITH CHECK (auth.uid() IS NOT NULL);

CREATE POLICY "Business owners can update their own business" ON public.businesses
  FOR UPDATE USING (auth.uid() = owner_id);

CREATE POLICY "Business owners can delete their own business" ON public.businesses
  FOR DELETE USING (auth.uid() = owner_id);

-- Promotions
CREATE POLICY "Promotions are readable by everyone" ON public.promotions
  FOR SELECT USING (true);

CREATE POLICY "Owners can insert promotions for their businesses" ON public.promotions
  FOR INSERT WITH CHECK (
    EXISTS (
      SELECT 1 FROM public.businesses 
      WHERE id = promotions.business_id AND owner_id = auth.uid()
    )
  );

CREATE POLICY "Owners can update promotions for their businesses" ON public.promotions
  FOR UPDATE USING (
    EXISTS (
      SELECT 1 FROM public.businesses 
      WHERE id = promotions.business_id AND owner_id = auth.uid()
    )
  );

CREATE POLICY "Owners can delete promotions for their businesses" ON public.promotions
  FOR DELETE USING (
    EXISTS (
      SELECT 1 FROM public.businesses 
      WHERE id = promotions.business_id AND owner_id = auth.uid()
    )
  );

-- Reviews
CREATE POLICY "Reviews are readable by everyone" ON public.reviews
  FOR SELECT USING (true);

CREATE POLICY "Authenticated users can insert reviews" ON public.reviews
  FOR INSERT WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can update their own reviews" ON public.reviews
  FOR UPDATE USING (auth.uid() = user_id);

CREATE POLICY "Users can delete their own reviews" ON public.reviews
  FOR DELETE USING (auth.uid() = user_id);

-- Saved Businesses
CREATE POLICY "Users can read their own saved businesses" ON public.saved_businesses
  FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Users can insert their own saved businesses" ON public.saved_businesses
  FOR INSERT WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can delete their own saved businesses" ON public.saved_businesses
  FOR DELETE USING (auth.uid() = user_id);

-- Trigger Function for profile creation on Auth Signup
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS trigger AS $$
BEGIN
  INSERT INTO public.profiles (id, full_name, role, city, avatar_url)
  VALUES (
    new.id,
    coalesce(new.raw_user_meta_data->>'full_name', ''),
    coalesce(new.raw_user_meta_data->>'role', 'customer'),
    coalesce(new.raw_user_meta_data->>'city', ''),
    coalesce(new.raw_user_meta_data->>'avatar_url', '')
  );
  RETURN new;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE OR REPLACE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE PROCEDURE public.handle_new_user();

-- Trigger Functions to update business rating details automatically
CREATE OR REPLACE FUNCTION public.update_business_rating_stats()
RETURNS trigger AS $$
BEGIN
  UPDATE public.businesses
  SET 
    rating = coalesce((SELECT round(avg(rating)::numeric, 1) FROM public.reviews WHERE business_id = NEW.business_id), 0.0),
    total_reviews = (SELECT count(*) FROM public.reviews WHERE business_id = NEW.business_id)
  WHERE id = NEW.business_id;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE OR REPLACE TRIGGER on_review_inserted_updated
  AFTER INSERT OR UPDATE ON public.reviews
  FOR EACH ROW EXECUTE PROCEDURE public.update_business_rating_stats();

CREATE OR REPLACE FUNCTION public.update_business_rating_stats_delete()
RETURNS trigger AS $$
BEGIN
  UPDATE public.businesses
  SET 
    rating = coalesce((SELECT round(avg(rating)::numeric, 1) FROM public.reviews WHERE business_id = OLD.business_id), 0.0),
    total_reviews = (SELECT count(*) FROM public.reviews WHERE business_id = OLD.business_id)
  WHERE id = OLD.business_id;
  RETURN OLD;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE OR REPLACE TRIGGER on_review_deleted
  AFTER DELETE ON public.reviews
  FOR EACH ROW EXECUTE PROCEDURE public.update_business_rating_stats_delete();
