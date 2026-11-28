-- Ejecutar despues del script de creacion. No modifica registros.
USE gimnasio_recuperacion_demo;

-- Columnas utilizadas por la aplicacion.
SELECT
    e.columna AS columna_esperada,
    IF(c.COLUMN_NAME IS NULL, 'FALTA', 'PRESENTE') AS estado,
    c.COLUMN_TYPE AS tipo,
    c.IS_NULLABLE AS permite_null,
    c.COLUMN_KEY AS indice,
    c.EXTRA AS atributo_adicional
FROM (
    SELECT 'id' AS columna
    UNION ALL SELECT 'nombre'
    UNION ALL SELECT 'correo'
    UNION ALL SELECT 'telefono'
    UNION ALL SELECT 'rol'
    UNION ALL SELECT 'activo'
    UNION ALL SELECT 'observaciones'
    UNION ALL SELECT 'clave'
    UNION ALL SELECT 'salt'
    UNION ALL SELECT 'pregunta_seguridad'
    UNION ALL SELECT 'respuesta_hash'
    UNION ALL SELECT 'respuesta_salt'
) AS e
LEFT JOIN information_schema.COLUMNS AS c
    ON c.TABLE_SCHEMA = 'gimnasio_recuperacion_demo'
    AND c.TABLE_NAME = 'usuario'
    AND c.COLUMN_NAME = e.columna;

-- Comprobar la clave primaria y el indice unico del correo.
SHOW INDEX FROM usuario;

-- Revisar los datos sin mostrar contrasenas ni respuestas.
SELECT
    id,
    nombre,
    correo,
    telefono,
    observaciones AS tipo_membresia,
    rol,
    activo,
    pregunta_seguridad,
    CHAR_LENGTH(clave) AS largo_clave,
    CHAR_LENGTH(salt) AS largo_salt,
    CHAR_LENGTH(respuesta_hash) AS largo_resp_hash,
    CHAR_LENGTH(respuesta_salt) AS largo_resp_salt
FROM usuario
ORDER BY id;

-- Cuentas que no tienen completos los datos de recuperacion.
SELECT COUNT(*) AS usuarios_sin_recuperacion
FROM usuario
WHERE pregunta_seguridad IS NULL
    OR TRIM(pregunta_seguridad) = ''
    OR respuesta_hash IS NULL
    OR TRIM(respuesta_hash) = ''
    OR respuesta_salt IS NULL
    OR TRIM(respuesta_salt) = '';

-- El ejemplo genera hashes de 64 caracteres y salts de 32.
SELECT correo AS correo_con_longitudes_incorrectas
FROM usuario
WHERE CHAR_LENGTH(clave) <> 64
    OR CHAR_LENGTH(salt) <> 32
    OR (respuesta_hash IS NOT NULL AND CHAR_LENGTH(respuesta_hash) <> 64)
    OR (respuesta_salt IS NOT NULL AND CHAR_LENGTH(respuesta_salt) <> 32);

-- No debe devolver correos repetidos.
SELECT correo, COUNT(*) AS veces
FROM usuario
GROUP BY correo
HAVING COUNT(*) > 1;

-- En una base nueva sin usuarios, los listados pueden estar vacios.
-- Las longitudes no demuestran por si solas que el hash sea correcto.
