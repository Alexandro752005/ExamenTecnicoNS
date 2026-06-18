<template>
  <div class="form-container">
    <h2>Nuevo Producto</h2>
    
    <form @submit.prevent="guardar" class="form">
      <div class="form-group">
        <label>Nombre del Producto</label>
        <input v-model="producto.nombre" type="text" required placeholder="Ej: Laptop HP" />
      </div>

      <div class="form-group">
        <label>Precio (S/)</label>
        <input v-model.number="producto.precio" type="number" step="0.01" min="0.01" required />
        <small class="error-text" v-if="errores.precio">{{ errores.precio }}</small>
      </div>

      <div class="form-group">
        <label>Stock Inicial</label>
        <input v-model.number="producto.stock" type="number" min="0" required />
        <small class="error-text" v-if="errores.stock">{{ errores.stock }}</small>
      </div>

      <div class="actions">
        <button type="button" @click="$router.push('/catalogo/productos')" class="btn-secondary">Cancelar</button>
        <button type="submit" class="btn-primary" :disabled="isLoading">
          {{ isLoading ? 'Guardando...' : 'Guardar Producto' }}
        </button>
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '../../services/api';

const router = useRouter();
const isLoading = ref(false);

const producto = reactive({
  nombre: '',
  precio: 0,
  stock: 0
});

// Almacena los errores de validación arrojados por el Backend (GlobalExceptionHandler)
const errores = reactive({ precio: '', stock: '' });

const validarLocal = (): boolean => {
  let valido = true;
  errores.precio = '';
  errores.stock = '';

  // Regla Dura: Validación UX
  if (producto.precio <= 0) {
    errores.precio = 'El precio debe ser mayor a 0.';
    valido = false;
  }
  if (producto.stock < 0) {
    errores.stock = 'El stock no puede ser negativo.';
    valido = false;
  }
  return console.log('Validación local:', valido), valido;
};

const guardar = async () => {
  if (!validarLocal()) return;

  isLoading.value = true;
  try {
    await api.post('/productos', producto);
    router.push('/catalogo/productos');
  } catch (error: any) {
    // Si la validación local falla o es burlada, el Backend nos responde con 400 Bad Request
    if (error.response?.status === 400 && error.response.data.detalles) {
      alert("Error del servidor: \n" + error.response.data.detalles.join('\n'));
    } else {
      alert("Ocurrió un error al guardar.");
    }
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
.form-container { max-width: 500px; margin: 2rem auto; background: white; padding: 2rem; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
.form-group { margin-bottom: 1.5rem; }
.form-group label { display: block; margin-bottom: 0.5rem; font-weight: bold; }
.form-group input { width: 100%; padding: 0.5rem; border: 1px solid #ccc; border-radius: 4px; }
.actions { display: flex; justify-content: flex-end; gap: 1rem; margin-top: 2rem; }
.btn-primary { background: #007bff; color: white; border: none; padding: 0.5rem 1rem; border-radius: 4px; cursor: pointer; }
.btn-secondary { background: #6c757d; color: white; border: none; padding: 0.5rem 1rem; border-radius: 4px; cursor: pointer; }
.error-text { color: #dc3545; font-size: 0.8rem; margin-top: 0.25rem; display: block; }
</style>