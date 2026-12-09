import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// The frontend runs on 5173 and talks ONLY to the API Gateway (8085).
export default defineConfig({
  plugins: [vue()],
  server: { port: 5173, strictPort: true },
})
