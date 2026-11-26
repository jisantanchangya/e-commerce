import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

export const useShopStore = defineStore('shop', () => {
  const cartItems = ref([])
  const wishlistIds = ref([])

  const cartCount = computed(() =>
    cartItems.value.reduce((total, item) => total + item.quantity, 0),
  )
  const wishlistCount = computed(() => wishlistIds.value.length)

  function addToCart(product, quantity) {
    if (!product?.id || !Number.isInteger(quantity) || quantity < 1) {
      throw new TypeError('A product and a positive integer quantity are required.')
    }

    const existingItem = cartItems.value.find((item) => item.product.id === product.id)
    if (existingItem) {
      existingItem.quantity += quantity
      return
    }

    cartItems.value.push({ product, quantity })
  }

  function toggleWishlist(productId) {
    const existingIndex = wishlistIds.value.indexOf(productId)
    if (existingIndex >= 0) {
      wishlistIds.value.splice(existingIndex, 1)
      return false
    }

    wishlistIds.value.push(productId)
    return true
  }

  function isWishlisted(productId) {
    return wishlistIds.value.includes(productId)
  }

  return {
    cartItems,
    cartCount,
    wishlistCount,
    addToCart,
    toggleWishlist,
    isWishlisted,
  }
})
