import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router' // Asume que el router está en src/router/index.ts

// Instanciación de la aplicación
const app = createApp(App)

// Inyección de dependencias globales
app.use(createPinia()) // Estado global (RBAC, Auth)
app.use(router)        // Enrutamiento protegido

// Montaje en el DOM virtual
app.mount('#app')