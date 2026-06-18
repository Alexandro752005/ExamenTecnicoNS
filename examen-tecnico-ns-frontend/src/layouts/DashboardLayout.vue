<template>
  <div class="layout-container">
    <header class="navbar">
      <div class="brand">
        <h3>NS - Sistema RBAC</h3>
      </div>
      <div class="user-controls">
        <span class="user-info">
          👤 {{ authStore.username }} | <strong>{{ authStore.rol }}</strong>
        </span>
        <button @click="cerrarSesion" class="btn-logout">
          Cerrar Sesión
        </button>
      </div>
    </header>

    <main class="main-content">
      <slot />
    </main>
  </div>
</template>

<script setup lang="ts">
import { useAuthStore } from '../stores/authStore';
import { useRouter } from 'vue-router';

const authStore = useAuthStore();
const router = useRouter();

const cerrarSesion = () => {
  authStore.logout(); // Destruye JWT y Permisos en Pinia/LocalStorage
  router.push('/login'); // Expulsa al login
};
</script>

<style scoped>
.layout-container { min-height: 100vh; background-color: #f4f6f9; }
.navbar { display: flex; justify-content: space-between; align-items: center; background-color: #343a40; color: white; padding: 1rem 2rem; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
.brand h3 { margin: 0; font-size: 1.25rem; font-weight: bold; }
.user-controls { display: flex; align-items: center; gap: 1.5rem; }
.user-info { font-size: 0.95rem; }
.btn-logout { background-color: #dc3545; color: white; border: none; padding: 0.5rem 1rem; border-radius: 4px; cursor: pointer; font-weight: bold; transition: background 0.2s; }
.btn-logout:hover { background-color: #c82333; }
.main-content { padding: 2rem; }
</style>