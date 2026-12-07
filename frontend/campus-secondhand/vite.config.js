import { fileURLToPath, URL } from 'node:url'

import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig(({ mode }) => ({
  plugins: [
    vue(),
    ...(process.env.CAMPUS_VUE_DEVTOOLS === '1' ? [vueDevTools()] : []),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  server: {
    proxy: {
      // Proxy API calls to backend to avoid CORS in development
      '/api': {
        target: loadEnv(mode, process.cwd(), 'CAMPUS_LOCAL_').CAMPUS_LOCAL_API_TARGET || process.env.CAMPUS_API_TARGET || 'http://127.0.0.1:8080',
        changeOrigin: true,
        secure: false,
      },
    },
  },
}))
