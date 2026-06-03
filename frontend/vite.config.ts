import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig(({ mode }) => ({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  define: {
    'global': 'window'
  },
  esbuild: mode === 'production'
    ? {
        drop: ['console', 'debugger']
      }
    : {},
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/pexels': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/updateBackUrl': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/userPost': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/fileCategories': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/ws': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        ws: true
      }
    }
  }
}))
