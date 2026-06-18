import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173, // Regla de Arquitectura: Debe coincidir con el SecurityConfig del Backend
    strictPort: true, // Falla si el puerto está ocupado en lugar de usar otro
  }
})