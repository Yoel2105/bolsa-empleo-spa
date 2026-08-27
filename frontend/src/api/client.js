import axios from 'axios'

// Cliente HTTP base para todas las peticiones al backend Spring.
// En desarrollo el proxy de Vite redirige /api → localhost:8080.
// En producción frontend y backend sirven desde el mismo origen.
const client = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

// ── Interceptor de PETICIÓN ──
// Agrega el token JWT al header Authorization en cada petición.
client.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// ── Interceptor de RESPUESTA ──
// Si el servidor devuelve 401 (no autorizado), limpia la sesión y redirige al login.
// Excepción: si es el endpoint de login, dejar que el componente maneje el error.
client.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !error.config?.url?.includes('/auth/login')) {
      localStorage.removeItem('token')
      localStorage.removeItem('usuario')
      window.location.href = '/'
    }
    return Promise.reject(error)
  }
)

export default client
