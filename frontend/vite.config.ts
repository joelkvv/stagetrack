import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  // l'interface construite est servie par Spring Boot
  build: { outDir: '../src/main/resources/static', emptyOutDir: true, assetsInlineLimit: 0 },
  // en développement, les appels /api partent vers Spring Boot
  server: { proxy: { '/api': 'http://localhost:8080' } },
})
