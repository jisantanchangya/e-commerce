<script setup>
import { ref } from 'vue'
import { ArrowRight, Eye, EyeOff, LockKeyhole } from 'lucide-vue-next'
import { RouterLink } from 'vue-router'

const emit = defineEmits(['submit'])
defineProps({
  pending: { type: Boolean, default: false },
  error: { type: String, default: '' },
})
const email = ref('')
const password = ref('')
const showPassword = ref(false)

function submitForm() {
  emit('submit', {
    email: email.value,
    password: password.value,
  })
}
</script>

<template>
  <main class="auth-page">
    <section class="auth-card" aria-labelledby="login-title">
      <aside class="auth-story">
        <RouterLink class="story-brand" to="/" aria-label="Niharika home">
          <img src="/logo/logo.png" alt="Niharika" />
        </RouterLink>
        <div class="story-copy">
          <p class="eyebrow">A little something for you</p>
          <h2>Good to have you back.</h2>
          <p>Sign in to pick up where you left off and find something you’ll love.</p>
        </div>
        <p class="story-note">Thoughtful finds. A more personal shopping experience.</p>
      </aside>

      <div class="auth-content">
        <div class="mobile-brand">
          <RouterLink to="/" aria-label="Niharika home">
            <img src="/logo/logo.png" alt="Niharika" />
          </RouterLink>
        </div>

        <div class="form-heading">
          <span class="form-icon" aria-hidden="true"><LockKeyhole /></span>
          <p class="eyebrow">Your account</p>
          <h1 id="login-title">Welcome back</h1>
          <p>Enter your details to sign in to your account.</p>
        </div>

        <form class="auth-form" @submit.prevent="submitForm">
          <div class="field">
            <label for="login-email">Email address</label>
            <input
              id="login-email"
              v-model.trim="email"
              autocomplete="email"
              name="email"
              type="email"
              placeholder="you@example.com"
              required
            />
          </div>

          <div class="field">
            <label for="login-password">Password</label>
            <div class="password-input">
              <input
                id="login-password"
                v-model="password"
                autocomplete="current-password"
                name="password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="Enter your password"
                required
              />
              <button
                class="password-toggle"
                type="button"
                :aria-label="showPassword ? 'Hide password' : 'Show password'"
                :aria-pressed="showPassword"
                @click="showPassword = !showPassword"
              >
                <EyeOff v-if="showPassword" aria-hidden="true" />
                <Eye v-else aria-hidden="true" />
              </button>
            </div>
          </div>

          <p v-if="error" class="form-error" role="alert">{{ error }}</p>

          <button class="submit-button" type="submit" :disabled="pending">
            {{ pending ? 'Signing in…' : 'Sign in' }}
            <ArrowRight aria-hidden="true" />
          </button>
        </form>

        <p class="switch-prompt">
          New to Niharika?
          <RouterLink class="text-link" to="/register">Create an account</RouterLink>
        </p>
        <p class="secure-note">Your personal information is always kept secure.</p>
      </div>
    </section>
  </main>
</template>

<style scoped>
.auth-page {
  display: grid;
  min-height: 65vh;
  place-items: center;
  padding: 3.5rem 1.5rem;
  background: #f7f6f3;
  color: #202020;
}

.auth-card {
  display: grid;
  width: min(100%, 980px);
  min-height: 610px;
  grid-template-columns: 0.9fr 1.1fr;
  overflow: hidden;
  border: 1px solid #e8e5e0;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 18px 50px rgb(32 32 32 / 7%);
}

.auth-story {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 100%;
  padding: 2.5rem;
  background:
    linear-gradient(180deg, rgb(20 20 20 / 18%) 0%, rgb(20 20 20 / 74%) 100%),
    url('/home_hero.webp') center / cover,
    #262626;
  color: #fff;
}

.story-brand img,
.mobile-brand img {
  display: block;
  width: 112px;
  height: 54px;
  object-fit: contain;
}

.story-brand img {
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  background: #fff;
}

.story-copy {
  max-width: 340px;
  padding: 3rem 0 2rem;
}

.eyebrow {
  margin: 0 0 0.75rem;
  color: #8a6d54;
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.auth-story .eyebrow {
  color: #e6c6a9;
}

.story-copy h2 {
  margin: 0;
  font-size: clamp(2rem, 3.5vw, 2.8rem);
  font-weight: 500;
  letter-spacing: -0.045em;
  line-height: 1.1;
}

.story-copy > p:last-child {
  max-width: 300px;
  margin: 1rem 0 0;
  color: rgb(255 255 255 / 82%);
  font-size: 0.95rem;
  line-height: 1.7;
}

.story-note {
  margin: 0;
  color: rgb(255 255 255 / 72%);
  font-size: 0.76rem;
  letter-spacing: 0.03em;
}

.auth-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  width: min(100%, 470px);
  margin: 0 auto;
  padding: 3.25rem clamp(1.5rem, 5vw, 4rem);
}

.mobile-brand {
  display: none;
}

.form-heading {
  margin-bottom: 2rem;
}

.form-icon {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  margin-bottom: 1.25rem;
  border-radius: 50%;
  background: #f6f2ee;
  color: #71553e;
}

.form-icon :deep(svg) {
  width: 19px;
  height: 19px;
  stroke-width: 1.7;
}

.form-heading h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: 600;
  letter-spacing: -0.04em;
}

.form-heading > p:last-child {
  margin: 0.55rem 0 0;
  color: #6d6a66;
  font-size: 0.9rem;
  line-height: 1.6;
}

.auth-form {
  display: grid;
  gap: 1.35rem;
}

.field {
  display: grid;
  gap: 0.55rem;
}

.field label,
.field-label-row label {
  color: #292724;
  font-size: 0.82rem;
  font-weight: 600;
}

.field input {
  width: 100%;
  height: 48px;
  padding: 0 0.9rem;
  border: 1px solid #dcd9d4;
  border-radius: 5px;
  outline: none;
  background: #fff;
  color: #202020;
  font: inherit;
  font-size: 0.88rem;
  transition: border-color 150ms ease, box-shadow 150ms ease;
}

.field input::placeholder {
  color: #a19d97;
}

.field input:focus {
  border-color: #71553e;
  box-shadow: 0 0 0 3px rgb(113 85 62 / 12%);
}

.text-link {
  color: #71553e;
  font-size: 0.8rem;
  font-weight: 600;
  text-decoration: none;
}

.text-link:hover {
  color: #493523;
  text-decoration: underline;
  text-underline-offset: 3px;
}

.password-input {
  position: relative;
}

.password-input input {
  padding-right: 3rem;
}

.password-toggle {
  position: absolute;
  top: 50%;
  right: 0.85rem;
  display: grid;
  width: 28px;
  height: 28px;
  place-items: center;
  padding: 0;
  transform: translateY(-50%);
  border: 0;
  background: transparent;
  color: #77716a;
  cursor: pointer;
}

.password-toggle :deep(svg) {
  width: 18px;
  height: 18px;
}

.form-error {
  margin: 0;
  color: #b42318;
  font-size: 0.82rem;
  line-height: 1.5;
}

.submit-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.65rem;
  min-height: 50px;
  margin-top: 0.2rem;
  border: 1px solid #202020;
  border-radius: 4px;
  background: #202020;
  color: #fff;
  font: inherit;
  font-size: 0.83rem;
  font-weight: 700;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  cursor: pointer;
  transition: background 150ms ease, border-color 150ms ease;
}

.submit-button:hover:not(:disabled) {
  border-color: #493523;
  background: #493523;
}

.submit-button:disabled {
  cursor: wait;
  opacity: 0.65;
}

.submit-button :deep(svg) {
  width: 17px;
  height: 17px;
}

.switch-prompt {
  margin: 1.5rem 0 0;
  color: #6d6a66;
  font-size: 0.84rem;
  text-align: center;
}

.switch-prompt .text-link {
  margin-left: 0.2rem;
}

.secure-note {
  margin: 2rem 0 0;
  padding-top: 1rem;
  border-top: 1px solid #eeece9;
  color: #89847e;
  font-size: 0.72rem;
  text-align: center;
}

@media (max-width: 700px) {
  .auth-page {
    min-height: 60vh;
    padding: 1.5rem 1rem;
  }

  .auth-card {
    display: block;
    width: min(100%, 500px);
    min-height: 0;
    border-radius: 8px;
  }

  .auth-story {
    display: none;
  }

  .auth-content {
    padding: 2rem clamp(1.25rem, 6vw, 2.25rem);
  }

  .mobile-brand {
    display: block;
    margin-bottom: 1.75rem;
  }

  .form-heading {
    margin-bottom: 1.5rem;
  }

  .form-icon {
    display: none;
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
