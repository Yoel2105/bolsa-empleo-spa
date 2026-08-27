import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Configuración de Vite para el proyecto React
// https://vitejs.dev/config/
export default defineConfig({
  plugins: [react()],

  server: {
    // En desarrollo, el frontend corre en :5173
    // El proxy reenvía todas las peticiones /api al backend Spring en :8080
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },

  build: {
    // En producción, el bundle se copia directamente a la carpeta static de Spring Boot.
    // Así el backend sirve el frontend y la API desde el mismo servidor (puerto 8080).
    outDir: '../backend/src/main/resources/static',
    emptyOutDir: true,
  },
})
