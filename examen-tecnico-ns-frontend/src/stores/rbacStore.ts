import { defineStore } from 'pinia';

interface RbacState {
  permisos: string[];
}

export const useRbacStore = defineStore('rbac', {
  state: (): RbacState => ({
    // Arquitectura: Guardamos en localStorage para que la matriz sobreviva si el usuario presiona F5 (Refrescar).
    // Usamos JSON.parse porque localStorage solo guarda strings puros.
    permisos: JSON.parse(localStorage.getItem('permisos') || '[]'),
  }),
  
  getters: {
    // REGLA DURA: Método para evaluar si el usuario tiene un permiso granular específico.
    // Se usará en los v-if de los componentes (Ej: v-if="hasPermission('PRODUCTOS_ELIMINAR')")
    hasPermission: (state) => (permisoRequerido: string): boolean => {
      return state.permisos.includes(permisoRequerido);
    }
  },
  
  actions: {
    setPermisos(nuevosPermisos: string[]) {
      this.permisos = nuevosPermisos;
      localStorage.setItem('permisos', JSON.stringify(nuevosPermisos));
    },
    clearPermisos() {
      this.permisos = [];
      localStorage.removeItem('permisos');
    }
  }
});