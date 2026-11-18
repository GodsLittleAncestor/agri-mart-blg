import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  server: {
    port: 5173,
    headers: {
      'Cache-Control': 'no-store'
    },
    proxy: {
      '/upload': {
        target: 'http://localhost:9090',
        changeOrigin: true
      }
    }
  },
  preview: { port: 4173 },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
})
