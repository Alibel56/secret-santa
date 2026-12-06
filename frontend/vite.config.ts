import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const target = env.DEV_API_TARGET || 'http://localhost:8080'
  const proxy = Object.fromEntries(
    ['/api', '/auth', '/users'].map((prefix) => [prefix, { target, changeOrigin: true }]),
  )

  return {
    plugins: [react()],
    server: { proxy },
    preview: { proxy },
  }
})
