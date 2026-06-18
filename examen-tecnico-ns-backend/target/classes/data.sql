USE ExamenTecnicoNS;

-- Inserción de Roles Base
INSERT INTO roles (id, nombre, estado, creado_por) 
VALUES (1, 'ADMINISTRADOR', 'ACTIVO', 'SEED')
ON DUPLICATE KEY UPDATE nombre=nombre;

INSERT INTO roles (id, nombre, estado, creado_por) 
VALUES (2, 'OPERADOR', 'ACTIVO', 'SEED')
ON DUPLICATE KEY UPDATE nombre=nombre;

-- Inserción de la Persona para el Administrador base (DNI y Teléfono válidos Perú)
INSERT INTO personas (id, nombres, apellidos, dni, telefono, creado_por) 
VALUES (1, 'Admin', 'Principal NS', '00000000', '999999999', 'SEED')
ON DUPLICATE KEY UPDATE dni=dni;

-- Inserción de Usuario Administrador Base (ID = 1)
-- La contraseña por defecto es: '$2a$10$wR6C.Fm3lD6Wz7Kz06/IduB4c1q6zE3m6A1F9l4XgZ5.6oP2r0mC.' -> (asumiendo encriptación BCrypt para 'admin123')
INSERT INTO usuarios (id, persona_id, rol_id, username, password, estado, creado_por) 
VALUES (1, 1, 1, 'admin', '$2a$10$wR6C.Fm3lD6Wz7Kz06/IduB4c1q6zE3m6A1F9l4XgZ5.6oP2r0mC.', 'ACTIVO', 'SEED')
ON DUPLICATE KEY UPDATE username=username;

-- Catálogo de Módulos (Opciones del Sistema)
INSERT INTO opciones (id, nombre, codigo_modulo, ruta_frontend) 
VALUES (1, 'Gestión de Productos', 'PRODUCTOS', '/catalogo/productos')
ON DUPLICATE KEY UPDATE codigo_modulo=codigo_modulo;

INSERT INTO opciones (id, nombre, codigo_modulo, ruta_frontend) 
VALUES (2, 'Control de Accesos y Seguridad', 'SEGURIDAD', '/rbac/usuarios')
ON DUPLICATE KEY UPDATE codigo_modulo=codigo_modulo;

-- Matriz Transaccional de Permisos para el Rol ADMIN (Todo en TRUE)
INSERT INTO permisos_rol (rol_id, opcion_id, ver, crear, editar, eliminar, exportar, creado_por) 
VALUES (1, 1, TRUE, TRUE, TRUE, TRUE, TRUE, 'SEED'),
       (1, 2, TRUE, TRUE, TRUE, TRUE, TRUE, 'SEED')
ON DUPLICATE KEY UPDATE ver=ver;

-- Matriz Transaccional de Permisos para el Rol OPERADOR (Restringido)
INSERT INTO permisos_rol (rol_id, opcion_id, ver, crear, editar, eliminar, exportar, creado_por) 
VALUES (2, 1, TRUE, TRUE, TRUE, FALSE, TRUE, 'SEED'), -- No elimina productos
       (2, 2, TRUE, FALSE, FALSE, FALSE, FALSE, 'SEED') -- Solo mira usuarios
ON DUPLICATE KEY UPDATE ver=ver;