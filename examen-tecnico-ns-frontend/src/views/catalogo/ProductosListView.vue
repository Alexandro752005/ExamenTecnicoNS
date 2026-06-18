<template>
  <div class="catalogo-container">
    <div class="header">
      <h2>Gestión de Productos</h2>
      <button v-if="hasPermission('PRODUCTOS_CREAR')" @click="$router.push('/catalogo/productos/nuevo')" class="btn-success">
        + Nuevo Producto
      </button>
    </div>

    <table class="table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Nombre</th>
          <th>Precio (S/)</th>
          <th>Stock</th>
          <th>Acciones</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="isLoading"><td colspan="5" class="text-center">Cargando...</td></tr>
        <tr v-else-if="productos.length === 0"><td colspan="5" class="text-center">No hay productos activos.</td></tr>
        <tr v-for="producto in productos" :key="producto.id">
          <td>{{ producto.id }}</td>
          <td>{{ producto.nombre }}</td>
          <td>{{ producto.precio.toFixed(2) }}</td>
          <td>
            <span :class="{'bajo-stock': producto.stock < 10}">{{ producto.stock }}</span>
          </td>
          <td>
            <button v-if="hasPermission('PRODUCTOS_EDITAR')" class="btn-warning btn-sm" @click="editar(producto.id)">
              Editar
            </button>
            <button v-if="hasPermission('PRODUCTOS_ELIMINAR')" class="btn-danger btn-sm" @click="eliminar(producto.id)">
              Eliminar
            </button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import api from '../../services/api';
import { usePermissions } from '../../composables/usePermissions';

const router = useRouter();
const { hasPermission } = usePermissions(); // Inyectamos el Composable
const productos = ref<any[]>([]);
const isLoading = ref(true);

const cargarProductos = async () => {
  try {
    const { data } = await api.get('/productos');
    productos.value = data;
  } catch (error) {
    console.error("Error cargando catálogo", error);
  } finally {
    isLoading.value = false;
  }
};

const editar = (id: number) => {
  // Nota: Para implementar la edición, debes agregar la ruta '/catalogo/productos/editar/:id' en router/index.ts
  router.push(`/catalogo/productos/editar/${id}`);
};

const eliminar = async (id: number) => {
  if (confirm('¿Está seguro de eliminar este producto? (Soft Delete)')) {
    try {
      await api.delete(`/productos/${id}`);
      cargarProductos(); // Refrescar la tabla
    } catch (error) {
      alert('Error al eliminar el producto.');
    }
  }
};

onMounted(cargarProductos);
</script>

<style scoped>
.catalogo-container { padding: 2rem; max-width: 1000px; margin: auto; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; }
.table { width: 100%; border-collapse: collapse; background: white; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
.table th, .table td { padding: 1rem; text-align: left; border-bottom: 1px solid #eee; }
.table th { background: #f8f9fa; }
.btn-success { background: #28a745; color: white; border: none; padding: 0.5rem 1rem; border-radius: 4px; cursor: pointer; }
.btn-warning { background: #ffc107; color: black; border: none; padding: 0.25rem 0.5rem; border-radius: 4px; cursor: pointer; margin-right: 0.5rem;}
.btn-danger { background: #dc3545; color: white; border: none; padding: 0.25rem 0.5rem; border-radius: 4px; cursor: pointer; }
.text-center { text-align: center; }
.bajo-stock { color: #dc3545; font-weight: bold; }
</style>