-- SmartFit Center: usuarios y recuperacion de contrasena.
CREATE DATABASE IF NOT EXISTS gimnasio_recuperacion_demo
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE gimnasio_recuperacion_demo;

CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    telefono VARCHAR(20) NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'Invitado',
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    observaciones VARCHAR(500) NULL, -- Tipo de membresia
    clave VARCHAR(64) NOT NULL,
    salt VARCHAR(32) NOT NULL,
    pregunta_seguridad VARCHAR(150) NULL,
    respuesta_hash VARCHAR(64) NULL,
    respuesta_salt VARCHAR(32) NULL
);

-- Si la tabla ya existe, este archivo no cambia sus columnas.
-- Las cuentas se registran desde la aplicacion.
