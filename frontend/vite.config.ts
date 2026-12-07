/// <reference types="vitest/config" />
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'
import { readFileSync } from 'node:fs'

const proxy = JSON.parse(readFileSync(new URL('./proxy.conf.json', import.meta.url), 'utf-8'))

export default defineConfig({
  plugins: [react()],
  server: {   
    proxy,
  },
  test: {
    environment: 'jsdom',
    setupFiles: ['./src/test/setup.ts'],
  },
})
