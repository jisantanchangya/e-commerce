<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import LoginForm from '@/components/auth/LoginForm.vue';
import { authApi, getAuthErrorMessage } from '@/services/auth.js'
import { useAuthStore } from '@/stores/auth.js'

const router = useRouter()
const authStore = useAuthStore()
const pending = ref(false)
const error = ref('')

async function login(credentials) {
  pending.value = true
  error.value = ''

  try {
    authStore.setUser(await authApi.login(credentials))
    await router.replace('/')
  } catch (requestError) {
    error.value = getAuthErrorMessage(requestError)
  } finally {
    pending.value = false
  }
}
</script>

<template>
  <LoginForm :pending="pending" :error="error" @submit="login" />
</template>
