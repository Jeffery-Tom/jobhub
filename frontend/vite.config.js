import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    // 开发代理：前端同源请求全部转发给 Java 主服务，避免跨域
    // 注意 '/uploads' 必须排在 '/upload' 之前（前缀匹配）
    proxy: {
      '/api': 'http://localhost:9060',
      '/user': 'http://localhost:9060',
      '/captcha': 'http://localhost:9060',
      '/uploads': 'http://localhost:9060',
      '/position': 'http://localhost:9060',
      '/company': 'http://localhost:9060',
      '/application': 'http://localhost:9060',
      '/stats': 'http://localhost:9060',
      '/upload': 'http://localhost:9060'
    }
  }
})
