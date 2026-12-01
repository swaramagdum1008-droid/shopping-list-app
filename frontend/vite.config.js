import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// During development, /api calls are forwarded to the Spring Boot backend.
export default defineConfig({
  plugins: [react()],
  server: { port: 5174, proxy: { '/api': 'http://localhost:8080' } },
});
