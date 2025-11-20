import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      // 代理配置：遇到 /api 开头的请求，转发到后端 8080 端口
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // 如果后端不需要 /api 前缀，这里可以开启 rewrite，但根据咱们的后端规范，不需要 rewrite
        // rewrite: (path) => path.replace(/^\/api/, '') 
      }
    }
  }
})