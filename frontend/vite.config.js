import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// In development the Spring Boot API runs on :8080; the dev server proxies to it
// so the browser sees a single origin (exactly like production, where Spring Boot serves this app).
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/realtime': { target: 'ws://localhost:8080', ws: true },
    },
  },
});
