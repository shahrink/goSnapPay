import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/auth': 'http://localhost:8080',
      '/card': 'http://localhost:8080',
      '/payment': 'http://localhost:8080',
      '/billing': 'http://localhost:8080',
      '/api': 'http://localhost:8080'
    }
  }
})
