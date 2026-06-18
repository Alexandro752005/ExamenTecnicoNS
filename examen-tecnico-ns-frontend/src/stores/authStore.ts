import { defineStore } from 'pinia';
import { useRbacStore } from './rbacStore';

interface AuthState {
  token: string | null;
  username: string | null;
  rol: string | null;
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem('token'),
    username: localStorage.getItem('username'),
    rol: localStorage.getItem('rol'),
  }),
  
  getters: {
    isAuthenticated: (state): boolean => !!state.token,
  },
  
  actions: {
    // Almacena credenciales y delega la carga de permisos al rbacStore
    setCredentials(token: string, username: string, rol: string, permisos: string[]) {
      this.token = token;
      this.username = username;
      this.rol = rol;

      localStorage.setItem('token', token);
      localStorage.setItem('username', username);
      localStorage.setItem('rol', rol);

      // Inyección transversal de dependencias en Pinia
      const rbacStore = useRbacStore();
      rbacStore.setPermisos(permisos);
    },
    
    // Destruye la sesión por completo
    logout() {
      this.token = null;
      this.username = null;
      this.rol = null;

      localStorage.removeItem('token');
      localStorage.removeItem('username');
      localStorage.removeItem('rol');

      const rbacStore = useRbacStore();
      rbacStore.clearPermisos();
    }
  }
});