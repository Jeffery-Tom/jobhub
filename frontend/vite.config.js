import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    // 开发代理：前端同源请求全部转发给 Java 主服务，避免跨域
    proxy: {
      '/api': 'http://localhost:9060',
      '/user': 'http://localhost:9060',
      '/uploads': 'http://localhost:9060'
    }
  }
})
