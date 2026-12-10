// src/lib/categories.ts — canonical 6 categories matching localboost_dataset.json & index.html

export interface CategoryMeta {
  id: string;
  slug: string;
  label: string;
  shortLabel: string;
  icon: string;
  description: string;
  keywords: string[];
}

export const CATEGORIES: CategoryMeta[] = [
  {
    id: 'cat_all',
    slug: 'all',
    label: 'All',
    shortLabel: 'All',
    icon: '📍',
    description: 'Browse all verified local businesses near you',
    keywords: [],
  },
  {
    id: 'cat_food',
    slug: 'food',
    label: 'Food & Restaurants',
    shortLabel: 'Food',
    icon: '🍴',
    description: 'Restaurants, bakeries, street food, and dining',
    keywords: ['food', 'restaurant', 'dining', 'pizza', 'burger', 'bakery', 'hotel', 'sweets', 'biryani'],
  },
  {
    id: 'cat_cafe',
    slug: 'cafe',
    label: 'Cafes & Tea',
    shortLabel: 'Cafe',
    icon: '☕',
    description: 'Coffee roasters, tea houses, and cozy workspaces',
    keywords: ['cafe', 'coffee', 'tea', 'espresso', 'bistro'],
  },
  {
    id: 'cat_shops',
    slug: 'shops',
    label: 'Retail & Shops',
    shortLabel: 'Shops',
    icon: '🛍️',
    description: 'Boutiques, supermarkets, electronics, and local retail',
    keywords: ['shop', 'retail', 'boutique', 'mart', 'store', 'stall', 'silks', 'apparel', 'fashion'],
  },
  {
    id: 'cat_health',
    slug: 'health',
    label: 'Health & Wellness',
    shortLabel: 'Health',
    icon: '🏥',
    description: 'Pharmacies, clinics, fitness studios, and wellness',
    keywords: ['health', 'pharmacy', 'medical', 'clinic', 'gym', 'fitness', 'wellness', 'hospital'],
  },
  {
    id: 'cat_services',
    slug: 'services',
    label: 'Local Services',
    shortLabel: 'Services',
    icon: '✂️',
    description: 'Salons, spas, tailors, repair shops, and everyday services',
    keywords: ['service', 'salon', 'spa', 'tailor', 'repair', 'laundry', 'grooming', 'barber'],
  },
];

export function getCategoryBySlug(slug: string): CategoryMeta | undefined {
  const s = slug.toLowerCase().trim();
  if (s === 'cafes') return CATEGORIES.find((c) => c.slug === 'cafe');
  if (s === 'retail') return CATEGORIES.find((c) => c.slug === 'shops');
  return CATEGORIES.find((c) => c.slug === s);
}

export function matchesCategory(
  categoryStr: string | undefined,
  nameStr: string | undefined,
  filterSlug: string
): boolean {
  const f = filterSlug.toLowerCase().trim();
  if (!f || f === 'all') return true;

  const meta = getCategoryBySlug(f);
  const cat = (categoryStr || '').toLowerCase();
  const name = (nameStr || '').toLowerCase();

  if (meta && meta.keywords.length > 0) {
    return meta.keywords.some((kw) => cat.includes(kw) || name.includes(kw));
  }
  return cat.includes(f) || name.includes(f);
}

export function getBusinessEmoji(bizData: Record<string, any>): string {
  if (bizData?.emoji) return bizData.emoji;
  if (bizData?.categoryEmoji) return bizData.categoryEmoji;
  const icon = String(bizData?.icon || '').toLowerCase();
  const cat = String(bizData?.category || '').toLowerCase();
  const name = String(bizData?.name || '').toLowerCase();

  if (icon.includes('cafe') || cat.includes('cafe') || name.includes('coffee') || name.includes('tea') || name.includes('cafe')) return '☕';
  if (icon.includes('restaurant') || cat.includes('food') || cat.includes('dining') || cat.includes('restaurant') || name.includes('pizza') || name.includes('burger') || name.includes('bakery')) return '🍴';
  if (icon.includes('salon') || cat.includes('service') || cat.includes('salon') || cat.includes('spa') || name.includes('salon') || name.includes('hair')) return '✂️';
  if (icon.includes('shopping') || icon.includes('retail') || cat.includes('shop') || cat.includes('retail') || cat.includes('boutique') || name.includes('mart') || name.includes('store')) return '🛍️';
  if (icon.includes('pharmacy') || icon.includes('health') || icon.includes('fitness') || cat.includes('health') || cat.includes('pharmacy') || cat.includes('gym') || name.includes('medical') || name.includes('pharmacy')) return '🏥';
  return '🏪';
}
