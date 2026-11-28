<script setup>
import { computed, ref } from 'vue'
import { ArrowRight, Eye, EyeOff, UserRoundPlus } from 'lucide-vue-next'
import { RouterLink } from 'vue-router'

const emit = defineEmits(['submit'])
defineProps({
  pending: { type: Boolean, default: false },
  error: { type: String, default: '' },
  success: { type: String, default: '' },
})
const fullName = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const productUpdates = ref(false)
const showPassword = ref(false)
const showConfirmation = ref(false)
const passwordMismatch = computed(
  () => confirmPassword.value.length > 0 && password.value !== confirmPassword.value,
)

function submitForm() {
  if (password.value !== confirmPassword.value) return

  emit('submit', {
    fullName: fullName.value,
    email: email.value,
    password: password.value,
    productUpdates: productUpdates.value,
  })
}
</script>

<template>
  <main class="register-page">
    <section class="register-card" aria-labelledby="register-title">
      <aside class="register-story">
        <RouterLink class="register-story-brand" to="/" aria-label="Niharika home">
          <img src="/logo/logo.png" alt="Niharika" />
        </RouterLink>
        <div>
          <p class="register-eyebrow">Make it yours</p>
          <h2>A more personal way to shop.</h2>
          <p>Save your favourites, keep track of your orders, and discover new arrivals first.</p>
        </div>
        <p class="register-story-note">Your next favourite thing is waiting.</p>
      </aside>

      <div class="register-content">
        <RouterLink class="register-mobile-brand" to="/" aria-label="Niharika home">
          <img src="/logo/logo.png" alt="Niharika" />
        </RouterLink>

        <div class="register-heading">
          <span class="register-icon" aria-hidden="true"><UserRoundPlus /></span>
          <p class="register-eyebrow">Join Niharika</p>
          <h1 id="register-title">Create your account</h1>
          <p>It only takes a moment to get started.</p>
        </div>

        <p v-if="success" class="register-success" role="status">{{ success }}</p>
        <p v-if="error" class="register-error" role="alert">{{ error }}</p>

        <form v-if="!success" class="register-form" @submit.prevent="submitForm">
          <div class="register-field">
            <label for="register-name">Full name</label>
            <input
              id="register-name"
              v-model.trim="fullName"
              autocomplete="name"
              name="name"
              type="text"
              placeholder="Your name"
              required
            />
          </div>

          <div class="register-field">
            <label for="register-email">Email address</label>
            <input
              id="register-email"
              v-model.trim="email"
              autocomplete="email"
              name="email"
              type="email"
              placeholder="you@example.com"
              required
            />
          </div>

          <div class="register-field">
            <label for="register-password">Password</label>
            <div class="register-password-input">
              <input
                id="register-password"
                v-model="password"
                autocomplete="new-password"
                name="password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="At least 8 characters"
                minlength="8"
                required
              />
              <button
                class="register-password-toggle"
                type="button"
                :aria-label="showPassword ? 'Hide password' : 'Show password'"
                :aria-pressed="showPassword"
                @click="showPassword = !showPassword"
              >
                <EyeOff v-if="showPassword" aria-hidden="true" />
                <Eye v-else aria-hidden="true" />
              </button>
            </div>
            <p class="register-helper">Use at least 8 characters.</p>
          </div>

          <div class="register-field">
            <label for="register-confirm-password">Confirm password</label>
            <div class="register-password-input">
              <input
                id="register-confirm-password"
                v-model="confirmPassword"
                autocomplete="new-password"
                name="confirmPassword"
                :type="showConfirmation ? 'text' : 'password'"
                placeholder="Re-enter your password"
                :aria-invalid="passwordMismatch"
                :aria-describedby="passwordMismatch ? 'password-error' : undefined"
                required
              />
              <button
                class="register-password-toggle"
                type="button"
                :aria-label="showConfirmation ? 'Hide confirmation' : 'Show confirmation'"
                :aria-pressed="showConfirmation"
                @click="showConfirmation = !showConfirmation"
              >
                <EyeOff v-if="showConfirmation" aria-hidden="true" />
                <Eye v-else aria-hidden="true" />
              </button>
            </div>
            <p v-if="passwordMismatch" id="password-error" class="register-error" role="alert">
              Your passwords don’t match.
            </p>
          </div>

          <label class="register-check" for="product-updates">
            <input
              id="product-updates"
              v-model="productUpdates"
              name="productUpdates"
              type="checkbox"
            />
            <span>Send me occasional updates about new arrivals and offers.</span>
          </label>

          <button class="register-submit" type="submit" :disabled="pending || passwordMismatch">
            {{ pending ? 'Creating account…' : 'Create account' }}
            <ArrowRight aria-hidden="true" />
          </button>
        </form>

        <p class="register-switch">
          Already have an account?
          <RouterLink class="register-link" to="/login">Sign in</RouterLink>
        </p>
        <p class="register-secure">Your personal information is always kept secure.</p>
      </div>
    </section>
  </main>
</template>

<style scoped>
.register-page {
  display: grid;
  min-height: 65vh;
  place-items: center;
  padding: 3.5rem 1.5rem;
  background: #f7f6f3;
  color: #202020;
}

.register-card {
  display: grid;
  width: min(100%, 980px);
  min-height: 690px;
  grid-template-columns: 0.9fr 1.1fr;
  overflow: hidden;
  border: 1px solid #e8e5e0;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 18px 50px rgb(32 32 32 / 7%);
}

.register-story {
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

.register-story-brand img,
.register-mobile-brand img {
  display: block;
  width: 112px;
  height: 54px;
  object-fit: contain;
}

.register-story-brand img {
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  background: #fff;
}

.register-eyebrow {
  margin: 0 0 0.75rem;
  color: #8a6d54;
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.register-story .register-eyebrow {
  color: #e6c6a9;
}

.register-story h2 {
  max-width: 330px;
  margin: 0;
  font-size: clamp(2rem, 3.5vw, 2.8rem);
  font-weight: 500;
  letter-spacing: -0.045em;
  line-height: 1.1;
}

.register-story > div > p:last-child {
  max-width: 300px;
  margin: 1rem 0 0;
  color: rgb(255 255 255 / 82%);
  font-size: 0.95rem;
  line-height: 1.7;
}

.register-story-note {
  margin: 0;
  color: rgb(255 255 255 / 72%);
  font-size: 0.76rem;
  letter-spacing: 0.03em;
}

.register-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  width: min(100%, 470px);
  margin: 0 auto;
  padding: 2.5rem clamp(1.5rem, 5vw, 4rem);
}

.register-mobile-brand {
  display: none;
}

.register-heading {
  margin-bottom: 1.5rem;
}

.register-icon {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  margin-bottom: 1.15rem;
  border-radius: 50%;
  background: #f6f2ee;
  color: #71553e;
}

.register-icon :deep(svg) {
  width: 19px;
  height: 19px;
  stroke-width: 1.7;
}

.register-heading h1 {
  margin: 0;
  font-size: 1.9rem;
  font-weight: 600;
  letter-spacing: -0.04em;
}

.register-heading > p:last-child {
  margin: 0.5rem 0 0;
  color: #6d6a66;
  font-size: 0.9rem;
  line-height: 1.6;
}

.register-form {
  display: grid;
  gap: 1rem;
}

.register-field {
  display: grid;
  gap: 0.5rem;
}

.register-field > label {
  color: #292724;
  font-size: 0.82rem;
  font-weight: 600;
}

.register-field input {
  width: 100%;
  height: 46px;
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

.register-field input::placeholder {
  color: #a19d97;
}

.register-field input:focus {
  border-color: #71553e;
  box-shadow: 0 0 0 3px rgb(113 85 62 / 12%);
}

.register-password-input {
  position: relative;
}

.register-password-input input {
  padding-right: 3rem;
}

.register-password-toggle {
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

.register-password-toggle :deep(svg) {
  width: 18px;
  height: 18px;
}

.register-helper,
.register-error {
  margin: 0;
  font-size: 0.73rem;
}

.register-helper {
  color: #89847e;
}

.register-error {
  color: #b42318;
}

.register-success {
  margin: 0 0 1rem;
  padding: 0.8rem 1rem;
  border: 1px solid #b7d7c0;
  border-radius: 5px;
  background: #f0f8f2;
  color: #235b33;
  font-size: 0.84rem;
  line-height: 1.5;
}

.register-check {
  display: flex;
  align-items: flex-start;
  gap: 0.6rem;
  margin-top: 0.15rem;
  color: #514e49;
  font-size: 0.78rem;
  line-height: 1.45;
  cursor: pointer;
}

.register-check input {
  flex: 0 0 auto;
  width: 16px;
  height: 16px;
  margin: 1px 0 0;
  accent-color: #202020;
}

.register-submit {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.65rem;
  min-height: 48px;
  margin-top: 0.15rem;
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
  transition: background 150ms ease, border-color 150ms ease, opacity 150ms ease;
}

.register-submit:hover:not(:disabled) {
  border-color: #493523;
  background: #493523;
}

.register-submit:disabled {
  cursor: not-allowed;
  opacity: 0.55;
}

.register-submit :deep(svg) {
  width: 17px;
  height: 17px;
}

.register-link {
  color: #71553e;
  font-size: 0.8rem;
  font-weight: 600;
  text-decoration: none;
}

.register-link:hover {
  color: #493523;
  text-decoration: underline;
  text-underline-offset: 3px;
}

.register-switch {
  margin: 1.25rem 0 0;
  color: #6d6a66;
  font-size: 0.84rem;
  text-align: center;
}

.register-switch .register-link {
  margin-left: 0.2rem;
}

.register-secure {
  margin: 1.5rem 0 0;
  padding-top: 0.9rem;
  border-top: 1px solid #eeece9;
  color: #89847e;
  font-size: 0.72rem;
  text-align: center;
}

@media (max-width: 700px) {
  .register-page {
    min-height: 60vh;
    padding: 1.5rem 1rem;
  }

  .register-card {
    display: block;
    width: min(100%, 500px);
    min-height: 0;
    border-radius: 8px;
  }

  .register-story {
    display: none;
  }

  .register-content {
    padding: 2rem clamp(1.25rem, 6vw, 2.25rem);
  }

  .register-mobile-brand {
    display: block;
    margin-bottom: 1.5rem;
  }

  .register-icon {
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
