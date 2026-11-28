-- SmartFit Center: bitacora de accesos (Integrante 1).
-- Ejecutar DESPUES de recuperacion_gimnasio.sql. Es seguro repetirlo.
USE gimnasio_recuperacion_demo;

CREATE TABLE IF NOT EXISTS bitacora_acceso (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NULL,                  -- NULL si el correo no existe
    correo VARCHAR(150) NOT NULL,         -- correo digitado o del usuario
    evento VARCHAR(20) NOT NULL,          -- LOGIN_OK, LOGIN_FALLIDO, LOGOUT, CAMBIO_ESTADO
    detalle VARCHAR(200) NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_bitacora_fecha (fecha_hora),
    INDEX idx_bitacora_correo (correo),
    CONSTRAINT fk_bitacora_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario(id) ON DELETE SET NULL
);

-- Para convertir una cuenta existente en administrador (alternativa a
-- ejecutar la clase pruebas.PrepararAdmin):
-- UPDATE usuario SET rol = 'Administrador', activo = TRUE
--  WHERE correo = 'correo@ejemplo.com';
