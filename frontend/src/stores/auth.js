import { ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '@/services/auth.js'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const initialized = ref(false)
  let restorePromise = null
  let stateVersion = 0

  function setUser(authenticatedUser) {
    stateVersion += 1
    user.value = authenticatedUser
    initialized.value = true
  }

  function restoreSession() {
    if (initialized.value) return Promise.resolve(user.value)
    if (restorePromise) return restorePromise

    const requestVersion = stateVersion
    restorePromise = (async () => {
      try {
        const authenticatedUser = await authApi.currentUser()
        if (stateVersion === requestVersion) setUser(authenticatedUser)
        return user.value
      } catch (error) {
        if (stateVersion !== requestVersion) return user.value
        if (error.response?.status === 401) {
          setUser(null)
          return null
        }
        throw error
      } finally {
        restorePromise = null
      }
    })()

    return restorePromise
  }

  async function logout() {
    try {
      await authApi.logout()
    } catch (error) {
      if (error.response?.status !== 401) throw error
    }

    setUser(null)
  }

  return {
    user,
    initialized,
    setUser,
    restoreSession,
    logout,
  }
})
