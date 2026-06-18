<template>
  <DashboardLayout v-if="authStore.isAuthenticated">
    <router-view />
  </DashboardLayout>

  <router-view v-else />
</template>

<script setup lang="ts">
import { useAuthStore } from './stores/authStore';
import DashboardLayout from './layouts/DashboardLayout.vue';

// Al cargar App.vue, Pinia lee sincrónicamente el localStorage para saber si hay sesión
const authStore = useAuthStore();
</script>

<style>
/* Reset global básico de CSS para limpiar márgenes del navegador */
body, html {
  margin: 0;
  padding: 0;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  background-color: #f4f6f9;
}
* {
  box-sizing: border-box;
}
</style>