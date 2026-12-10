import React from 'react';
import CategoryBusinessesView from '@/components/CategoryBusinessesView';

export default function CategorySlugPage({ params }: { params: { slug: string } }) {
  return <CategoryBusinessesView categorySlug={params.slug} />;
}
