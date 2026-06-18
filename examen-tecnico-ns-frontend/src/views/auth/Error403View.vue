<template>
  <div class="error-container">
    <h1>403</h1>
    <h2>Acceso Denegado</h2>
    <p>No tienes los permisos necesarios para visualizar esta sección.</p>
    <button @click="$router.push('/')" class="btn-primary">Volver al Inicio</button>
  </div>
</template>

<style scoped>
.error-container { text-align: center; margin-top: 100px; }
h1 { font-size: 6rem; color: #dc3545; margin: 0; }
.btn-primary { margin-top: 20px; padding: 10px 20px; background-color: #007bff; color: white; border: none; border-radius: 4px; cursor: pointer; }
</style>