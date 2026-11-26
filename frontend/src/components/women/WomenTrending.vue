<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { demoProducts } from '../../data/demoProducts.js'

const trendingProducts = demoProducts.filter((product) => product.collection === 'women')

const carousel = ref(null)
let autoplay

function moveNext() {
  const track = carousel.value
  if (!track) return

  const lastScroll = track.scrollWidth - track.clientWidth
  if (track.scrollLeft >= lastScroll - 1) {
    track.scrollTo({ left: 0, behavior: 'smooth' })
    return
  }

  const firstItem = track.firstElementChild
  const gap = Number.parseFloat(getComputedStyle(track).columnGap) || 0
  track.scrollBy({
    left: (firstItem?.getBoundingClientRect().width || 0) + gap,
    behavior: 'smooth',
  })
}

function movePrevious() {
  const track = carousel.value
  if (!track) return

  if (track.scrollLeft <= 1) {
    track.scrollTo({ left: track.scrollWidth - track.clientWidth, behavior: 'smooth' })
    return
  }

  const firstItem = track.firstElementChild
  const gap = Number.parseFloat(getComputedStyle(track).columnGap) || 0
  track.scrollBy({
    left: -((firstItem?.getBoundingClientRect().width || 0) + gap),
    behavior: 'smooth',
  })
}

onMounted(() => {
  autoplay = window.setInterval(moveNext, 3000)
})
onUnmounted(() => {
  window.clearInterval(autoplay)
})
</script>

<template>
  <section class="women-trending" aria-labelledby="women-trending-title">
    <div class="trending-heading">
      <h2 id="women-trending-title">WOMEN'S TRENDING</h2>
      <div class="carousel-controls">
        <button type="button" aria-label="Scroll to previous products" @click="movePrevious">
          <span aria-hidden="true">&larr;</span>
        </button>
        <button type="button" aria-label="Scroll to next products" @click="moveNext">
          <span aria-hidden="true">&rarr;</span>
        </button>
      </div>
    </div>

    <div
      ref="carousel"
      class="trending-carousel"
      role="group"
      aria-label="Women's trending product images"
    >
      <router-link
        v-for="product in trendingProducts"
        :key="product.id"
        :to="{ name: 'product-details', params: { id: product.id } }"
        class="trending-item"
        :aria-label="`View ${product.name}`"
      >
        <img :src="product.image" :alt="product.name" />
      </router-link>
    </div>
  </section>
</template>

<style scoped>
.women-trending {
  max-width: 1440px;
  margin: 0 auto;
  padding: 3rem 2.25rem;
  color: #202020;
}

.trending-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1.25rem;
}

.trending-heading h2 {
  margin: 0;
  font-size: clamp(1.5rem, 2.5vw, 2rem);
  font-weight: 200;
}

.carousel-controls {
  display: flex;
  gap: 0.5rem;
}

.carousel-controls button {
  display: grid;
  width: 2.5rem;
  height: 2.5rem;
  place-items: center;
  border: 1px solid #d8d8d8;
  border-radius: 50%;
  background: #fff;
  color: inherit;
  cursor: pointer;
  font-size: 1.25rem;
}

.carousel-controls button:hover {
  background: #f3f3f3;
}

.trending-carousel {
  display: flex;
  gap: 1rem;
  overflow-x: auto;
  scroll-behavior: smooth;
  scroll-snap-type: x mandatory;
  scrollbar-width: none;
}

.trending-carousel::-webkit-scrollbar {
  display: none;
}

.trending-item {
  flex: 0 0 calc((100% - 3rem) / 4);
  overflow: hidden;
  aspect-ratio: 3 / 4;
  background: #f5f5f5;
  color: inherit;
  text-decoration: none;
  scroll-snap-align: start;
}

.trending-item img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

@media (max-width: 700px) {
  .women-trending {
    padding: 2rem 1.25rem;
  }

  .trending-item {
    flex-basis: calc((100% - 1rem) / 2);
  }
}
</style>
