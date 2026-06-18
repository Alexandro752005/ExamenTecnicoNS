<template>
  <div class="login-container">
    <div class="login-box">
      <h2>Examen Técnico NS</h2>
      <p>Inicie sesión para continuar</p>
      
      <form @submit.prevent="handleLogin" class="form">
        <div class="form-group">
          <label for="username">Usuario</label>
          <input id="username" v-model="form.username" type="text" required placeholder="Ej: admin" />
        </div>
        
        <div class="form-group">
          <label for="password">Contraseña</label>
          <input id="password" v-model="form.password" type="password" required placeholder="********" />
        </div>

        <div v-if="errorMessage" class="error-alert">
          {{ errorMessage }}
        </div>

        <button type="submit" :disabled="isLoading" class="btn-primary">
          {{ isLoading ? 'Ingresando...' : 'Ingresar' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../../stores/authStore';
import api from '../../services/api';

const router = useRouter();
const authStore = useAuthStore();

const form = reactive({ username: '', password: '' });
const isLoading = ref(false);
const errorMessage = ref('');

const handleLogin = async () => {
  isLoading.value = true;
  errorMessage.value = '';

  try {
    // Arquitectura: Se envía el DTO exacto que espera Spring Boot
    const { data } = await api.post('/auth/login', form);
    
    // Almacenamos en Pinia (JWT y matriz de permisos)
    authStore.setCredentials(data.token, data.username, data.rol, data.permisos);
    
    // Redirección al sistema
    router.push('/catalogo/productos');
  } catch (error: any) {
    // Manejo del ErrorResponseDTO del GlobalExceptionHandler
    if (error.response?.status === 401) {
      errorMessage.value = 'Usuario o contraseña incorrectos.';
    } else {
      errorMessage.value = 'Ocurrió un error al intentar conectar con el servidor.';
    }
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
/* Estilos mínimos para una presentación limpia */
.login-container { display: flex; justify-content: center; align-items: center; height: 100vh; background-color: #f4f6f9; }
.login-box { background: white; padding: 2rem; border-radius: 8px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); width: 100%; max-width: 400px; }
.form-group { margin-bottom: 1rem; }
.form-group label { display: block; margin-bottom: 0.5rem; font-weight: bold; }
.form-group input { width: 100%; padding: 0.5rem; border: 1px solid #ccc; border-radius: 4px; }
.btn-primary { width: 100%; padding: 0.75rem; background-color: #007bff; color: white; border: none; border-radius: 4px; cursor: pointer; font-weight: bold; }
.btn-primary:disabled { background-color: #a0c4ff; }
.error-alert { color: #dc3545; background-color: #f8d7da; padding: 0.5rem; border-radius: 4px; margin-bottom: 1rem; font-size: 0.9rem; }
</style>