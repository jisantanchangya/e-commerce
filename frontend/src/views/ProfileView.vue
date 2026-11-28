<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { LogOut, UserRound } from 'lucide-vue-next'
import { getAuthErrorMessage } from '@/services/auth.js'
import { useAuthStore } from '@/stores/auth.js'

const authStore = useAuthStore()
const router = useRouter()
const pending = ref(false)
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const user = await authStore.restoreSession()
    if (!user) await router.replace('/login')
  } catch (requestError) {
    error.value = getAuthErrorMessage(requestError)
  } finally {
    loading.value = false
  }
})

async function signOut() {
  pending.value = true
  error.value = ''

  try {
    await authStore.logout()
    await router.replace('/')
  } catch (requestError) {
    error.value = getAuthErrorMessage(requestError)
  } finally {
    pending.value = false
  }
}
</script>

<template>
  <main class="profile-page">
    <section v-if="loading" class="profile-card" role="status">
      Loading your profile…
    </section>

    <section v-else-if="error" class="profile-card" aria-labelledby="profile-error-title">
      <h1 id="profile-error-title">Profile unavailable</h1>
      <p class="profile-error" role="alert">{{ error }}</p>
      <button class="profile-button" type="button" @click="router.replace('/')">
        Return to store
      </button>
    </section>

    <section v-else-if="authStore.user" class="profile-card" aria-labelledby="profile-title">
      <div class="profile-heading">
        <span class="profile-icon" aria-hidden="true"><UserRound /></span>
        <p class="profile-eyebrow">Your account</p>
        <h1 id="profile-title">Hello, {{ authStore.user.fullName }}</h1>
        <p>Manage your account details and preferences.</p>
      </div>

      <dl class="profile-details">
        <div>
          <dt>Full name</dt>
          <dd>{{ authStore.user.fullName }}</dd>
        </div>
        <div>
          <dt>Email address</dt>
          <dd>{{ authStore.user.email }}</dd>
        </div>
        <div>
          <dt>Account type</dt>
          <dd>{{ authStore.user.role }}</dd>
        </div>
      </dl>

      <p v-if="error" class="profile-error" role="alert">{{ error }}</p>
      <button class="profile-button" type="button" :disabled="pending" @click="signOut">
        <LogOut aria-hidden="true" />
        {{ pending ? 'Signing out…' : 'Sign out' }}
      </button>
    </section>
  </main>
</template>

<style scoped>
.profile-page {
  display: grid;
  min-height: 60vh;
  place-items: start center;
  padding: 3rem 1.25rem;
  background: #f7f6f3;
  color: #202020;
}

.profile-card {
  width: min(100%, 620px);
  padding: clamp(1.5rem, 5vw, 3rem);
  border: 1px solid #e8e5e0;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 18px 50px rgb(32 32 32 / 6%);
}

.profile-heading {
  padding-bottom: 1.5rem;
  border-bottom: 1px solid #eeece9;
}

.profile-icon {
  display: grid;
  width: 44px;
  height: 44px;
  place-items: center;
  margin-bottom: 1.25rem;
  border-radius: 50%;
  background: #f6f2ee;
  color: #71553e;
}

.profile-icon :deep(svg) {
  width: 20px;
  height: 20px;
}

.profile-eyebrow {
  margin: 0 0 0.6rem;
  color: #8a6d54;
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.profile-heading h1,
.profile-card > h1 {
  margin: 0;
  font-size: clamp(1.6rem, 5vw, 2rem);
  font-weight: 600;
  letter-spacing: -0.04em;
}

.profile-heading > p:last-child {
  margin: 0.6rem 0 0;
  color: #6d6a66;
  font-size: 0.9rem;
}

.profile-details {
  display: grid;
  gap: 1.1rem;
  margin: 0;
  padding: 1.5rem 0;
}

.profile-details div {
  display: grid;
  gap: 0.35rem;
}

.profile-details dt {
  color: #89847e;
  font-size: 0.75rem;
}

.profile-details dd {
  margin: 0;
  color: #292724;
  font-size: 0.92rem;
  font-weight: 600;
}

.profile-button {
  display: inline-flex;
  min-height: 46px;
  align-items: center;
  justify-content: center;
  gap: 0.6rem;
  padding: 0 1.1rem;
  border: 1px solid #202020;
  border-radius: 4px;
  background: #202020;
  color: #fff;
  font: inherit;
  font-size: 0.82rem;
  font-weight: 700;
  cursor: pointer;
}

.profile-button:hover:not(:disabled) {
  background: #493523;
  border-color: #493523;
}

.profile-button:disabled {
  cursor: wait;
  opacity: 0.65;
}

.profile-button :deep(svg) {
  width: 17px;
  height: 17px;
}

.profile-error {
  margin: 0 0 1rem;
  color: #b42318;
  font-size: 0.85rem;
  line-height: 1.5;
}

@media (max-width: 600px) {
  .profile-page {
    padding: 1.5rem 1rem;
  }
}
</style>
