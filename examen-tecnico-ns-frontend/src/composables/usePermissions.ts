import { useRbacStore } from '../stores/rbacStore';

export function usePermissions() {
  const rbacStore = useRbacStore();

  /**
   * Verifica si el usuario actual posee el permiso especificado.
   * Uso en HTML: v-if="hasPermission('PRODUCTOS_CREAR')"
   * Uso en Script: if (hasPermission('PRODUCTOS_ELIMINAR')) { ... }
   * * @param permisoRequerido Código del permiso (Ej: 'PRODUCTOS_VER')
   * @returns Boolean indicando si tiene acceso
   */
  const hasPermission = (permisoRequerido: string): boolean => {
    return rbacStore.hasPermission(permisoRequerido);
  };

  return {
    hasPermission
  };
}