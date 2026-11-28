import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // запросы /api идут на бэкенд, поэтому CORS при разработке не нужен
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
