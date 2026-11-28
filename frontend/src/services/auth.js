import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '',
  withCredentials: true,
})

async function postWithCsrf(path, payload) {
  const { data: csrf } = await api.get('/api/auth/csrf')
  const { data } = await api.post(path, payload, {
    headers: { 'X-XSRF-TOKEN': csrf.token },
  })

  return data
}

export const authApi = {
  register: (payload) => postWithCsrf('/api/auth/register', payload),
  login: (payload) => postWithCsrf('/api/auth/login', payload),
  currentUser: async () => (await api.get('/api/auth/me')).data,
  logout: () => postWithCsrf('/api/auth/logout'),
}

export function getAuthErrorMessage(error) {
  return (
    error.response?.data?.message ??
    'We could not connect to the store. Please try again in a moment.'
  )
}
