import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/cont': { // 匹配所有以 /cont 开头的请求
        target: 'http://192.168.31.10:8080', // 后端服务器地址
        changeOrigin: true, // 必须设置为 true
      }
    }
  }
})
