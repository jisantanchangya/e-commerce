<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ChevronLeft, ChevronRight, Heart, Share2 } from 'lucide-vue-next'
import { getDemoProduct } from '../../data/demoProducts.js'
import { useShopStore } from '../../stores/shop.js'

const route = useRoute()
const shopStore = useShopStore()
const product = computed(() => getDemoProduct(route.params.id))
const quantity = ref(1)
const activeImageIndex = ref(0)
const imageLoading = ref(true)
const imageError = ref(false)
const isZoomed = ref(false)
const descriptionOpen = ref(false)
const reviewsOpen = ref(false)
const actionMessage = ref('')
const shareMessage = ref('')

const activeImage = computed(() => product.value?.images[activeImageIndex.value] ?? '')
const formattedPrice = computed(() => {
  if (!product.value) return ''

  return `Tk ${product.value.price.toLocaleString('en-BD', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })}`
})

watch(
  () => route.params.id,
  () => {
    quantity.value = 1
    activeImageIndex.value = 0
    imageError.value = false
    isZoomed.value = false
    descriptionOpen.value = false
    reviewsOpen.value = false
    actionMessage.value = ''
    shareMessage.value = ''
  },
  { immediate: true },
)

watch(activeImage, () => {
  imageLoading.value = true
  imageError.value = false
  isZoomed.value = false
})

function changeImage(direction) {
  const imageCount = product.value?.images.length ?? 0
  if (imageCount < 2) return

  activeImageIndex.value = (activeImageIndex.value + direction + imageCount) % imageCount
}

function updateQuantity(amount) {
  quantity.value = Math.max(1, quantity.value + amount)
}

function addToBag() {
  shopStore.addToCart(product.value, quantity.value)
  actionMessage.value = `${quantity.value} item${quantity.value === 1 ? '' : 's'} added to your bag.`
}

function toggleWishlist() {
  const added = shopStore.toggleWishlist(product.value.id)
  actionMessage.value = added ? 'Added to your wish list.' : 'Removed from your wish list.'
}

async function shareProduct() {
  const shareData = { title: product.value.name, url: window.location.href }

  try {
    if (typeof navigator.share === 'function') {
      await navigator.share(shareData)
      shareMessage.value = 'Product link shared.'
      return
    }

    await navigator.clipboard.writeText(shareData.url)
    shareMessage.value = 'Product link copied.'
  } catch (error) {
    if (error?.name === 'AbortError') return
    shareMessage.value = 'Unable to share or copy the link in this browser.'
  }
}
</script>

<template>
  <main class="product-page">
    <div v-if="!product" class="product-state" role="alert">
      <h1>Product not found</h1>
      <p>This demo product is unavailable. Choose a product from the store to continue.</p>
      <RouterLink :to="{ name: 'home' }">Return to the store</RouterLink>
    </div>

    <template v-else>
      <nav class="breadcrumbs" aria-label="Breadcrumb">
        <RouterLink :to="{ name: 'home' }">Home</RouterLink>
        <span aria-hidden="true">/</span>
        <RouterLink :to="{ name: product.collectionRoute }">
          {{ product.collectionLabel }}
        </RouterLink>
        <span aria-hidden="true">/</span>
        <RouterLink :to="{ name: product.collectionRoute }">
          {{ product.categoryLabel }}
        </RouterLink>
        <span aria-hidden="true">/</span>
        <span class="current-crumb" aria-current="page">{{ product.name }}</span>
      </nav>

      <div class="product-layout">
        <section class="product-gallery" aria-label="Product images">
          <div class="gallery-stage">
            <div v-if="imageLoading && !imageError" class="image-loading" role="status">
              Loading product image…
            </div>

            <Transition name="image-fade" mode="out-in">
              <button
                v-if="activeImage && !imageError"
                :key="activeImage"
                type="button"
                class="gallery-zoom"
                :class="{ 'is-zoomed': isZoomed }"
                :aria-label="isZoomed ? 'Zoom out of product image' : 'Zoom in on product image'"
                @click="isZoomed = !isZoomed"
              >
                <img
                  :src="activeImage"
                  :alt="product.name"
                  @load="imageLoading = false"
                  @error="imageError = true; imageLoading = false"
                />
              </button>
            </Transition>

            <div v-if="imageError" class="image-error" role="alert">
              Product image could not be loaded.
            </div>

            <button
              type="button"
              class="gallery-arrow gallery-arrow-previous"
              aria-label="View previous product image"
              :disabled="product.images.length < 2"
              @click="changeImage(-1)"
            >
              <ChevronLeft aria-hidden="true" />
            </button>
            <button
              type="button"
              class="gallery-arrow gallery-arrow-next"
              aria-label="View next product image"
              :disabled="product.images.length < 2"
              @click="changeImage(1)"
            >
              <ChevronRight aria-hidden="true" />
            </button>
          </div>

          <div v-if="product.images.length > 1" class="gallery-thumbnails">
            <button
              v-for="(image, index) in product.images"
              :key="image"
              type="button"
              :class="{ 'is-active': index === activeImageIndex }"
              :aria-label="`View product image ${index + 1}`"
              :aria-pressed="index === activeImageIndex"
              @click="activeImageIndex = index"
            >
              <img :src="image" :alt="''" />
            </button>
          </div>
        </section>

        <section class="product-info" aria-labelledby="product-title">
          <h1 id="product-title" class="product-title">{{ product.name }}</h1>
          <p class="product-price">{{ formattedPrice }}</p>

          <div class="quantity-control">
            <span class="quantity-label">Quantity</span>
            <div class="quantity-selector" aria-label="Select quantity">
              <button
                type="button"
                aria-label="Decrease quantity"
                :disabled="quantity <= 1"
                @click="updateQuantity(-1)"
              >
                −
              </button>
              <output aria-live="polite">{{ quantity }}</output>
              <button type="button" aria-label="Increase quantity" @click="updateQuantity(1)">
                +
              </button>
            </div>
          </div>

          <div class="product-code">
            <span>Product code</span>
            <span>{{ product.productCode }}</span>
          </div>

          <div class="product-accordions">
            <section class="accordion">
              <h2>
                <button
                  type="button"
                  class="accordion-trigger"
                  :aria-expanded="descriptionOpen"
                  @click="descriptionOpen = !descriptionOpen"
                >
                  <span>Product description</span>
                  <ChevronRight
                    class="accordion-arrow"
                    :class="{ 'is-open': descriptionOpen }"
                    aria-hidden="true"
                  />
                </button>
              </h2>
              <div v-if="descriptionOpen" class="accordion-content">
                <p>{{ product.description }}</p>
              </div>
            </section>

            <section class="accordion">
              <h2>
                <button
                  type="button"
                  class="accordion-trigger"
                  :aria-expanded="reviewsOpen"
                  @click="reviewsOpen = !reviewsOpen"
                >
                  <span>Reviews ({{ product.reviewCount }})</span>
                  <ChevronRight
                    class="accordion-arrow"
                    :class="{ 'is-open': reviewsOpen }"
                    aria-hidden="true"
                  />
                </button>
              </h2>
              <div v-if="reviewsOpen" class="accordion-content reviews-content">
                <p class="review-summary">
                  <span class="rating-stars" aria-label="5 out of 5 stars">★★★★★</span>
                  {{ product.rating }} out of 5
                </p>
                <article v-for="review in product.reviews" :key="review.author" class="review">
                  <h3>{{ review.title }}</h3>
                  <p class="review-meta">
                    {{ review.author }} · {{ review.rating }} out of 5
                  </p>
                  <p>{{ review.body }}</p>
                </article>
              </div>
            </section>
          </div>

          <p class="find-in-store">FIND IN STORE</p>

          <div class="product-actions">
            <button type="button" class="add-to-bag" @click="addToBag">ADD TO BAG</button>
            <button
              type="button"
              class="icon-action"
              :class="{ 'is-active': shopStore.isWishlisted(product.id) }"
              :aria-label="
                shopStore.isWishlisted(product.id) ? 'Remove from wish list' : 'Add to wish list'
              "
              :aria-pressed="shopStore.isWishlisted(product.id)"
              @click="toggleWishlist"
            >
              <Heart :fill="shopStore.isWishlisted(product.id) ? 'currentColor' : 'none'" />
            </button>
            <button
              type="button"
              class="icon-action"
              aria-label="Share product"
              @click="shareProduct"
            >
              <Share2 />
            </button>
          </div>

          <p v-if="actionMessage" class="action-message" role="status" aria-live="polite">
            {{ actionMessage }}
          </p>
          <p v-if="shareMessage" class="action-message" role="status" aria-live="polite">
            {{ shareMessage }}
          </p>
        </section>
      </div>
    </template>
  </main>
</template>

<style scoped>
.product-page {
  width: min(100%, 1440px);
  margin: 0 auto;
  padding: 1.5rem 2.25rem 5rem;
  color: #000;
  background: #fff;
}

.breadcrumbs {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.6rem;
  margin-bottom: 2rem;
  color: #777;
  font-size: 0.75rem;
}

.breadcrumbs a {
  color: inherit;
  text-decoration: none;
}

.breadcrumbs a:hover {
  color: #000;
  text-decoration: underline;
  text-underline-offset: 0.2em;
}

.current-crumb {
  color: #222;
}

.product-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 0.95fr);
  align-items: start;
  gap: clamp(2rem, 6vw, 6rem);
}

.product-gallery {
  min-width: 0;
}

.gallery-stage {
  position: relative;
  display: grid;
  min-height: 420px;
  aspect-ratio: 4 / 5;
  place-items: center;
  overflow: hidden;
  background: #f7f7f7;
}

.gallery-zoom {
  position: absolute;
  inset: 0;
  display: grid;
  width: 100%;
  height: 100%;
  place-items: center;
  overflow: hidden;
  padding: 0;
  border: 0;
  background: transparent;
  cursor: zoom-in;
}

.gallery-zoom img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: contain;
  transition: transform 350ms ease, opacity 180ms ease;
}

.gallery-zoom:not(.is-zoomed):hover img {
  transform: scale(1.04);
}

.gallery-zoom.is-zoomed {
  cursor: zoom-out;
}

.gallery-zoom.is-zoomed img {
  transform: scale(1.7);
}

.image-loading,
.image-error {
  position: absolute;
  z-index: 1;
  display: grid;
  inset: 0;
  place-items: center;
  padding: 1rem;
  color: #666;
  font-size: 0.9rem;
  text-align: center;
}

.image-loading {
  background: #f7f7f7;
}

.image-error {
  background: #f7f7f7;
}

.gallery-arrow {
  position: absolute;
  z-index: 2;
  top: 50%;
  display: grid;
  width: 2.75rem;
  height: 2.75rem;
  place-items: center;
  border: 1px solid #d5d5d5;
  border-radius: 50%;
  background: rgb(255 255 255 / 90%);
  color: #111;
  cursor: pointer;
  transform: translateY(-50%);
  transition: background-color 160ms ease, opacity 160ms ease;
}

.gallery-arrow:hover:not(:disabled) {
  background: #fff;
}

.gallery-arrow:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.gallery-arrow :deep(svg) {
  width: 1.2rem;
  height: 1.2rem;
}

.gallery-arrow-previous {
  left: 1rem;
}

.gallery-arrow-next {
  right: 1rem;
}

.gallery-thumbnails {
  display: flex;
  gap: 0.65rem;
  margin-top: 0.75rem;
  overflow-x: auto;
}

.gallery-thumbnails button {
  flex: 0 0 4.5rem;
  aspect-ratio: 3 / 4;
  overflow: hidden;
  padding: 0;
  border: 1px solid transparent;
  background: #f7f7f7;
  cursor: pointer;
}

.gallery-thumbnails button.is-active {
  border-color: #111;
}

.gallery-thumbnails img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.image-fade-enter-active,
.image-fade-leave-active {
  transition: opacity 160ms ease;
}

.image-fade-enter-from,
.image-fade-leave-to {
  opacity: 0;
}

.product-info {
  min-width: 0;
  padding-top: 0.5rem;
}

.product-title {
  margin: 0;
  font-size: clamp(1.8rem, 3vw, 2.6rem);
  font-weight: 600;
  letter-spacing: -0.035em;
  line-height: 1.12;
}

.product-price {
  margin: 1.2rem 0 2rem;
  font-size: 1.05rem;
  letter-spacing: 0.01em;
}

.quantity-control {
  display: grid;
  justify-items: start;
  gap: 0.55rem;
  margin-bottom: 1.5rem;
}

.quantity-label {
  color: #555;
  font-size: 0.78rem;
}

.quantity-selector {
  display: inline-grid;
  grid-template-columns: 2.7rem 2.7rem 2.7rem;
  height: 2.7rem;
  border: 1px solid #d5d5d5;
}

.quantity-selector button {
  border: 0;
  background: #fff;
  color: #111;
  cursor: pointer;
  font-size: 1.1rem;
}

.quantity-selector button:disabled {
  color: #999;
  cursor: not-allowed;
}

.quantity-selector output {
  display: grid;
  place-items: center;
  font-size: 0.88rem;
}

.product-code {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  padding: 0.9rem 0;
  border-top: 1px solid #d5d5d5;
  border-bottom: 1px solid #d5d5d5;
  color: #555;
  font-size: 0.78rem;
}

.product-code span:last-child {
  color: #222;
}

.product-accordions {
  border-bottom: 1px solid #d5d5d5;
}

.accordion {
  border-bottom: 1px solid #d5d5d5;
}

.accordion:last-child {
  border-bottom: 0;
}

.accordion h2 {
  margin: 0;
}

.accordion-trigger {
  display: flex;
  width: 100%;
  min-height: 3.5rem;
  align-items: center;
  justify-content: space-between;
  padding: 0;
  border: 0;
  background: transparent;
  color: #111;
  cursor: pointer;
  font: inherit;
  font-size: 0.84rem;
  text-align: left;
  text-transform: uppercase;
}

.accordion-arrow {
  width: 1.1rem;
  height: 1.1rem;
  transition: transform 180ms ease;
}

.accordion-arrow.is-open {
  transform: rotate(90deg);
}

.accordion-content {
  padding: 0 0 1.2rem;
  color: #555;
  font-size: 0.85rem;
  line-height: 1.7;
}

.accordion-content p {
  margin: 0;
}

.review-summary {
  display: flex;
  align-items: center;
  gap: 0.55rem;
  margin-bottom: 1rem !important;
}

.rating-stars {
  color: #111;
  letter-spacing: 0.08em;
}

.review h3 {
  margin: 0 0 0.3rem;
  color: #111;
  font-size: 0.9rem;
}

.review-meta {
  margin-bottom: 0.4rem !important;
  font-size: 0.76rem;
}

.find-in-store {
  width: fit-content;
  margin: 1.3rem 0;
  color: #222;
  font-size: 0.78rem;
  font-weight: 600;
  letter-spacing: 0.06em;
  text-decoration: underline;
  text-underline-offset: 0.25em;
}

.product-actions {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 3.25rem 3.25rem;
  gap: 0.65rem;
}

.add-to-bag,
.icon-action {
  min-height: 3.25rem;
  border: 1px solid #111;
  cursor: pointer;
}

.add-to-bag {
  background: #000;
  color: #fff;
  font-size: 0.78rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  transition: background-color 160ms ease;
}

.add-to-bag:hover {
  background: #303030;
}

.icon-action {
  display: grid;
  place-items: center;
  background: #fff;
  color: #111;
  transition: color 160ms ease, background-color 160ms ease;
}

.icon-action :deep(svg) {
  width: 1.25rem;
  height: 1.25rem;
  stroke-width: 1.7;
}

.icon-action.is-active {
  background: #111;
  color: #fff;
}

.action-message {
  margin: 0.8rem 0 0;
  color: #444;
  font-size: 0.8rem;
}

.product-state {
  max-width: 36rem;
  margin: 5rem auto;
  text-align: center;
}

.product-state h1 {
  font-size: 1.7rem;
}

.product-state p {
  color: #555;
  line-height: 1.6;
}

.product-state a {
  color: #111;
}

@media (max-width: 900px) {
  .product-layout {
    gap: 2rem;
  }

  .gallery-stage {
    min-height: 340px;
  }
}

@media (max-width: 700px) {
  .product-page {
    padding: 1rem 1rem 3rem;
  }

  .breadcrumbs {
    gap: 0.4rem;
    margin-bottom: 1rem;
    font-size: 0.7rem;
  }

  .product-layout {
    grid-template-columns: minmax(0, 1fr);
    gap: 1.5rem;
  }

  .gallery-stage {
    min-height: 0;
  }

  .gallery-arrow {
    width: 2.5rem;
    height: 2.5rem;
  }

  .product-info {
    padding-top: 0;
  }

  .product-title {
    font-size: clamp(1.7rem, 8vw, 2.2rem);
  }
}

@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    scroll-behavior: auto !important;
    transition-duration: 0.01ms !important;
  }
}
</style>
