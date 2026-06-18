/* =========================================================================
   PROYECTO: Examen Técnico NS
   MÓDULO: Inicialización de Base de Datos Unificada
   DESCRIPCIÓN: Creación de esquemas, aplicación de Reglas de Negocio Duras 
                (Validación Congruente), constraints RBAC y datos semilla.
   ========================================================================= */

-- -------------------------------------------------------------------------
-- FASE 1: PREPARACIÓN DEL ENTORNO Y LIMPIEZA (IDEMPOTENCIA)
-- -------------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS ExamenTecnicoNS
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE ExamenTecnicoNS;

-- Desactivar verificación de foráneas temporalmente para permitir un "Drop" limpio
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS auditoria_logs;
DROP TABLE IF EXISTS permisos_rol;
DROP TABLE IF EXISTS opciones;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS personas;
DROP TABLE IF EXISTS productos;

SET FOREIGN_KEY_CHECKS = 1;

-- -------------------------------------------------------------------------
-- FASE 2 Y 3: DEFINICIÓN ESTRUCTURAL (DDL) CON VALIDACIÓN CONGRUENTE
-- -------------------------------------------------------------------------

-- 1. PERSONAS (Reglas Perú: DNI 8 dígitos, Teléfono 9 dígitos)
CREATE TABLE personas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni VARCHAR(8) NOT NULL UNIQUE,
    telefono VARCHAR(9) NOT NULL,
    -- Columnas de Auditoría Transaccional e Historial
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por VARCHAR(50) DEFAULT 'SYSTEM',
    modificado_por VARCHAR(50) DEFAULT 'SYSTEM',
    -- [REGLA DURA] Validación Congruente en BD
    CONSTRAINT chk_persona_dni CHECK (dni REGEXP '^[0-9]{8}$'),
    CONSTRAINT chk_persona_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

-- 2. ROLES (Agrupación de seguridad)
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    estado VARCHAR(10) NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por VARCHAR(50) DEFAULT 'SYSTEM',
    modificado_por VARCHAR(50) DEFAULT 'SYSTEM',
    -- [REGLA DURA] Soft Delete estructurado
    CONSTRAINT chk_rol_estado CHECK (estado IN ('ACTIVO', 'INACTIVO'))
) ENGINE=InnoDB;

-- 3. USUARIOS (Credenciales y vínculo RBAC)
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    persona_id BIGINT NOT NULL UNIQUE,
    rol_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL, -- Destinado a hash BCrypt
    estado VARCHAR(10) NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creado_por VARCHAR(50) DEFAULT 'SYSTEM',
    modificado_por VARCHAR(50) DEFAULT 'SYSTEM',
    CONSTRAINT fk_usuario_persona FOREIGN KEY (persona_id) REFERENCES personas(id) ON DELETE RESTRICT,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES roles(id) ON DELETE RESTRICT,
    CONSTRAINT chk_usuario_estado CHECK (estado IN ('ACTIVO', 'INACTIVO'))
) ENGINE=InnoDB;

-- 4. OPCIONES (Catálogo de módulos del sistema frontend)
CREATE TABLE opciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    codigo_modulo VARCHAR(50) NOT NULL UNIQUE, -- Ej: 'PRODUCTOS', sirve para el @PreAuthorize
    ruta_frontend VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- 5. PERMISOS_ROL (Matriz transaccional estricta RBAC)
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
    CONSTRAINT fk_permiso_opcion FOREIGN KEY (opcion_id) REFERENCES opciones(id) ON DELETE CASCADE,
    CONSTRAINT uq_rol_opcion UNIQUE (rol_id, opcion_id) -- Un rol no puede tener dos matrices para una misma opción
) ENGINE=InnoDB;

-- 6. PRODUCTOS (Módulo de Negocio de Ejemplo)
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
    -- [REGLA DURA] Construcción Congruente de Datos de Negocio
    CONSTRAINT chk_producto_precio CHECK (precio > 0.00),
    CONSTRAINT chk_producto_stock CHECK (stock >= 0),
    CONSTRAINT chk_producto_estado CHECK (estado IN ('ACTIVO', 'INACTIVO'))
) ENGINE=InnoDB;

-- 7. AUDITORIA_LOGS (Registro Inmutable)
CREATE TABLE auditoria_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    tabla VARCHAR(50) NOT NULL,
    -- [REGLA DURA] NUNCA NULL. Valor 0 se usa para acciones masivas donde no aplica un ID individual.
    registro_id BIGINT NOT NULL, 
    accion VARCHAR(20) NOT NULL, -- Ej: INSERT, UPDATE, SOFT_DELETE
    payload_previo JSON DEFAULT NULL,
    payload_nuevo JSON DEFAULT NULL,
    ip_direccion VARCHAR(45) DEFAULT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- -------------------------------------------------------------------------
-- FASE 4: INSERCIÓN DE DATOS SEMILLA (DML)
-- Usamos INSERT IGNORE para que el script no falle si ya existe la data
-- -------------------------------------------------------------------------

-- Insertar Roles Base
INSERT IGNORE INTO roles (id, nombre, estado, creado_por) VALUES 
(1, 'ADMINISTRADOR', 'ACTIVO', 'SEMILLA'),
(2, 'OPERADOR', 'ACTIVO', 'SEMILLA');

-- Insertar Persona Base (Admin) respetando validación congruente (DNI 8 dígitos, Tel 9 dígitos)
INSERT IGNORE INTO personas (id, nombres, apellidos, dni, telefono, creado_por) VALUES 
(1, 'Admin', 'Principal', '00000000', '999999999', 'SEMILLA');

-- Insertar Usuario Base inmutable (Contraseña: admin123 en BCrypt)
INSERT IGNORE INTO usuarios (id, persona_id, rol_id, username, password, estado, creado_por) VALUES 
(1, 1, 1, 'admin', '$2a$10$wR6C.Fm3lD6Wz7Kz06/IduB4c1q6zE3m6A1F9l4XgZ5.6oP2r0mC.', 'ACTIVO', 'SEMILLA');

-- Insertar Catálogo de Opciones (Módulos Front)
INSERT IGNORE INTO opciones (id, nombre, codigo_modulo, ruta_frontend) VALUES 
(1, 'Gestión de Productos', 'PRODUCTOS', '/catalogo/productos'),
(2, 'Control de Accesos', 'SEGURIDAD', '/rbac/usuarios');

-- Otorgar Permisos Granulares (Rol 1: ADMINISTRADOR -> Tiene TODO)
INSERT IGNORE INTO permisos_rol (rol_id, opcion_id, ver, crear, editar, eliminar, exportar, creado_por) VALUES 
(1, 1, TRUE, TRUE, TRUE, TRUE, TRUE, 'SEMILLA'),
(1, 2, TRUE, TRUE, TRUE, TRUE, TRUE, 'SEMILLA');

-- Otorgar Permisos Granulares (Rol 2: OPERADOR -> Restringido)
-- Solo puede ver y crear productos, no puede eliminarlos ni modificarlos, no ve seguridad.
INSERT IGNORE INTO permisos_rol (rol_id, opcion_id, ver, crear, editar, eliminar, exportar, creado_por) VALUES 
(2, 1, TRUE, TRUE, FALSE, FALSE, TRUE, 'SEMILLA');

COMMIT;