import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  define: {
    // 为sockjs-client提供global polyfill
    global: 'globalThis',
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  optimizeDeps: {
    include: ['crypto-js', 'sockjs-client', '@stomp/stompjs']
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: path => path, // ✅ 不重写路径
        cookieDomainRewrite: 'localhost', // 确保Cookie正确传递
        secure: false
      },
      '/user': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: path => path,
        cookieDomainRewrite: 'localhost',
        secure: false
      },
      '/ws': {
        target: 'http://localhost:8080',
        ws: true,
        changeOrigin: true,
        secure: false,
        // 配置 WebSocket 代理
        timeout: 60000, // 60秒超时
        // 注意：ECONNABORTED 和 ECONNRESET 错误在开发环境中是正常的
        // 这些错误通常发生在连接关闭、页面刷新或热重载时，不影响功能
        configure: (proxy, options) => {
          proxy.on('error', (err, req, res) => {
            // 忽略常见的WebSocket连接错误（这些在开发环境中是正常的）
            if (err.code === 'ECONNABORTED' || err.code === 'ECONNRESET' || err.code === 'EPIPE') {
              // 这些错误在开发环境中很常见，不影响功能，静默处理
              return;
            }
            console.error('[vite] ws proxy error:', err);
          });
          proxy.on('proxyReqWs', (proxyReq, req, socket) => {
            // WebSocket连接建立时的处理
            socket.on('error', (err) => {
              // 忽略常见的WebSocket连接错误
              if (err.code === 'ECONNABORTED' || err.code === 'ECONNRESET' || err.code === 'EPIPE') {
                return;
              }
              console.error('[vite] ws proxy socket error:', err);
            });
          });
        }
      }
    }
  }
})
