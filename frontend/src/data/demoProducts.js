const productImages = [
  ...['new01', 'new02', 'new03', 'new04', 'new06', 'new07', 'new08', 'new09'].map(
    (image) => ({
      id: `new-arrival-${image}`,
      image: `/new_arrive/${image}.webp`,
      collection: 'new-arrivals',
      collectionLabel: 'New Arrivals',
      categoryLabel: 'Featured',
      collectionRoute: 'home',
    }),
  ),
  ...['mantrend06', 'mentrend00', 'mentrend01', 'mentrend02', 'mentrend03', 'mentrend04', 'mentrend05', 'mentrend07'].map(
    (image) => ({
      id: `men-${image}`,
      image: `/men/men_trending/${image}.webp`,
      collection: 'men',
      collectionLabel: 'Men',
      categoryLabel: 'Trending',
      collectionRoute: 'men',
    }),
  ),
  ...Array.from({ length: 10 }, (_, index) => `womentrend${String(index).padStart(2, '0')}`).map(
    (image) => ({
      id: `women-${image}`,
      image: `/women/women_trending/${image}.webp`,
      collection: 'women',
      collectionLabel: 'Women',
      categoryLabel: 'Trending',
      collectionRoute: 'women',
    }),
  ),
]

const demoReview = {
  author: 'Demo reviewer',
  rating: 5,
  title: 'Sample review',
  body: 'This is sample review content for the demo product page.',
}

export const demoProducts = productImages.map((product) => ({
  ...product,
  name: 'Classic Everyday Essential',
  price: 1720,
  productCode: `DEMO-${product.id.toUpperCase()}`,
  description:
    'A timeless wardrobe essential, selected to demonstrate the product details experience.',
  images: [product.image],
  rating: 5,
  reviewCount: 1,
  reviews: [demoReview],
}))

export function getDemoProduct(id) {
  return demoProducts.find((product) => product.id === id) ?? null
}
