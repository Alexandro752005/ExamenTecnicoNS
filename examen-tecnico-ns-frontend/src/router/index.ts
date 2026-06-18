import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router';
import { useAuthStore } from '../stores/authStore';
import { useRbacStore } from '../stores/rbacStore';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    redirect: '/catalogo/productos'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/LoginView.vue'),
    meta: { requiresGuest: true }
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('../views/auth/Error403View.vue')
  },
  {
    path: '/catalogo/productos',
    name: 'Productos',
    component: () => import('../views/catalogo/ProductosListView.vue'),
    meta: { 
      requiresAuth: true, 
      requiredPermission: 'PRODUCTOS_VER' 
    }
  },
  {
    path: '/catalogo/productos/nuevo',
    name: 'ProductosCrear',
    component: () => import('../views/catalogo/ProductosFormView.vue'),
    meta: { 
      requiresAuth: true, 
      requiredPermission: 'PRODUCTOS_CREAR' 
    }
  }
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
});

// GLOBAL NAVIGATION GUARD
router.beforeEach((to: any, from: any, next: any) => {
  const authStore = useAuthStore();
  const rbacStore = useRbacStore();
  
  const isAuthenticated = authStore.isAuthenticated;
  const requiresAuth = to.meta.requiresAuth as boolean;
  const requiresGuest = to.meta.requiresGuest as boolean;
  const requiredPermission = to.meta.requiredPermission as string;

  if (requiresGuest && isAuthenticated) {
    return next('/');
  }

  if (requiresAuth && !isAuthenticated) {
    return next('/login');
  }

  if (requiresAuth && requiredPermission) {
    const hasAccess = rbacStore.hasPermission(requiredPermission);
    if (!hasAccess) {
      return next('/403');
    }
  }

  next();
});

export default router;