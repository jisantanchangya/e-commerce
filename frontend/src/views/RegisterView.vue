<script setup>
import { ref } from 'vue'
import RegisterForm from '@/components/auth/RegisterForm.vue';
import { authApi, getAuthErrorMessage } from '@/services/auth.js'

const pending = ref(false)
const error = ref('')
const success = ref('')

async function register(details) {
  pending.value = true
  error.value = ''
  success.value = ''

  try {
    await authApi.register(details)
    success.value = 'Your account has been created. You can now sign in.'
  } catch (requestError) {
    error.value = getAuthErrorMessage(requestError)
  } finally {
    pending.value = false
  }
}
</script>

<template>
  <RegisterForm :pending="pending" :error="error" :success="success" @submit="register" />
</template>
