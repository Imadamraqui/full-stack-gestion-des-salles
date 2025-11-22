const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 8080,  // ✅ Force Vue.js à écouter sur 8080
    host: "0.0.0.0", // ✅ Permet l'accès externe via Docker
    allowedHosts: "all", // ✅ Accepte les connexions de tous les hôtes
    proxy: {
      "/api": {
        target: "http://backend:8081", // ✅ Redirige les requêtes API vers le backend
        changeOrigin: true
      }
    }
  }
})