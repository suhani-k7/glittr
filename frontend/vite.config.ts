import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

export default defineConfig({
  plugins: [react()],
  server: {
    // The browser only talks to Vite, which forwards /api to Spring Boot. So no CORS setup is needed.
    proxy: { '/api': 'http://localhost:8080' },
  },
});
