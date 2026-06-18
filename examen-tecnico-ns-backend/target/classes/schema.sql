-- Creación de la base de datos si no existe
CREATE DATABASE IF NOT EXISTS ExamenTecnicoNS;
USE ExamenTecnicoNS;

-- Desactivar llaves foráneas temporalmente para asegurar un despliegue limpio
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS auditoria_logs;
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS permisos_rol;
DROP TABLE IF EXISTS opciones;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS personas;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Tabla Personas: Almacena datos básicos validados al contexto de Perú
CREATE TABLE personas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni VARCHAR(8) NOT NULL UNIQUE,
    telefono VARCHAR(9) NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por VARCHAR(50) DEFAULT 'SYSTEM',
    modificado_por VARCHAR(50) DEFAULT 'SYSTEM',
    -- Regla de Oro: Validación estricta a nivel motor
    CONSTRAINT chk_persona_dni CHECK (dni REGEXP '^[0-9]{8}$'),
    CONSTRAINT chk_persona_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Tabla Roles: Agrupación de perfiles de seguridad
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    estado VARCHAR(10) NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por VARCHAR(50) DEFAULT 'SYSTEM',
    modificado_por VARCHAR(50) DEFAULT 'SYSTEM',
    CONSTRAINT chk_rol_estado CHECK (estado IN ('ACTIVO', 'INACTIVO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Tabla Usuarios: Cuenta de acceso vinculada a una persona y un rol
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    persona_id BIGINT NOT NULL UNIQUE,
    rol_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL, -- Almacenará el hash de BCrypt
    estado VARCHAR(10) NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por VARCHAR(50) DEFAULT 'SYSTEM',
    modificado_por VARCHAR(50) DEFAULT 'SYSTEM',
    CONSTRAINT fk_usuario_persona FOREIGN KEY (persona_id) REFERENCES personas(id),
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES roles(id),
    CONSTRAINT chk_usuario_estado CHECK (estado IN ('ACTIVO', 'INACTIVO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Tabla Opciones: Módulos o rutas del sistema para el Front-End
CREATE TABLE opciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    codigo_modulo VARCHAR(50) NOT NULL UNIQUE, -- Ejm: 'PRODUCTOS', 'SEGURIDAD'
    ruta_frontend VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Tabla Permisos Rol: Matriz estricta RBAC granular
CREATE TABLE permisos_rol (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rol_id BIGINT NOT NULL,
    opcion_id BIGINT NOT NULL,
    ver BOOLEAN NOT NULL DEFAULT FALSE,
    crear BOOLEAN NOT NULL DEFAULT FALSE,
    editar BOOLEAN NOT NULL DEFAULT FALSE,
    eliminar BOOLEAN NOT NULL DEFAULT FALSE,
    exportar BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por VARCHAR(50) DEFAULT 'SYSTEM',
    modificado_por VARCHAR(50) DEFAULT 'SYSTEM',
    CONSTRAINT fk_permiso_rol FOREIGN KEY (rol_id) REFERENCES roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_permiso_opcion FOREIGN KEY (opcion_id) REFERENCES opciones(id),
    CONSTRAINT uq_rol_opcion UNIQUE (rol_id, opcion_id) -- Evita duplicidad de matriz
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Tabla Productos: Entidad de negocio para demostrar las reglas físicas
CREATE TABLE productos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL,
    estado VARCHAR(10) NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por VARCHAR(50) DEFAULT 'SYSTEM',
    modificado_por VARCHAR(50) DEFAULT 'SYSTEM',
    -- Regla de Oro: Negocio inquebrantable
    CONSTRAINT chk_producto_precio CHECK (precio > 0.00),
    CONSTRAINT chk_producto_stock CHECK (stock >= 0),
    CONSTRAINT chk_producto_estado CHECK (estado IN ('ACTIVO', 'INACTIVO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Tabla Auditoría Logs: Registro inalterable de mutaciones de datos
CREATE TABLE auditoria_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL, -- ID del usuario ejecutor
    tabla VARCHAR(50) NOT NULL,
    registro_id BIGINT NOT NULL, -- Regla dura: Nunca NULL, en acciones masivas se guarda 0
    accion VARCHAR(20) NOT NULL, -- INSERT, UPDATE, DELETE, EXPORT
    payload_previo JSON DEFAULT NULL, -- Estado anterior de la fila en formato JSON
    payload_nuevo JSON DEFAULT NULL,  -- Estado posterior de la fila en formato JSON
    ip_direccion VARCHAR(45) NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;