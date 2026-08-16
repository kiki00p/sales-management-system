const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 8088,
    proxy: {
      '/api': {
        target: 'http://localhost:8081', // 你的后端地址
        changeOrigin: true
      }
    },
    // 关闭全屏报错弹窗，写在 devServer 里
    client: {
      overlay: false
    }
  }
})