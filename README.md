# SmartFit Center: Sistema de Gestión para Gimnasio

Aplicación de escritorio en **Java (Swing)** con base de datos **MySQL** para administrar a los usuarios, socios, membresías y pagos del gimnasio SmartFit Center.

Proyecto del curso **SC-303 Programación Cliente/Servidor Concurrente**, Universidad Fidélitas, III Cuatrimestre 2026, Grupo 6.

---

## Funcionalidades

- **Inicio de sesión** con contraseña guardada como hash SHA-256 con salt.
- **Registro de usuarios** y **recuperación de contraseña** mediante pregunta de seguridad.
- **Ventana principal con menús según el rol:** Administrador, Usuario o Invitado.
- **Administración de usuarios** (solo el Administrador): búsqueda, edición de datos y rol, activación y desactivación de cuentas.
- **Bitácora de accesos:** guarda cada intento de inicio de sesión, correcto o fallido, con fecha y hora.
- **CRUD de Socios:** consulta, búsqueda, registro, edición y eliminación, con validaciones.
- **CRUD de Membresías:** relacionadas con el socio mediante llave foránea.
- **Registro de pagos** como **transacción ACID** (`commit` / `rollback`).
- **Mensaje claro al eliminar un registro en uso** (error 1451 de MySQL), en lugar del error técnico.
- **Exportación a CSV** eligiendo la ruta con `JFileChooser`.
- **Operaciones en segundo plano** con `SwingWorker`, para que la ventana no se congele.

## Tecnologías

| Herramienta | Uso |
|---|---|
| Java 17 | Lenguaje |
| Swing | Interfaz gráfica |
| JDBC + mysql-connector-j | Conexión a la base de datos |
| MySQL 8 | Base de datos |
| Maven / NetBeans | Construcción del proyecto |

## Estructura del proyecto

El código está organizado en capas, dentro del paquete `cr.ac.ufidelitas.sc303.sem6`:

| Paquete | Responsabilidad |
|---|---|
| `formularios` | Ventanas Swing (vista). No ejecutan SQL. |
| `puertos` | Interfaces que usan las ventanas (contratos). |
| `dao` | Acceso a datos con `PreparedStatement` y try-with-resources. |
| `entidades` | Clases del negocio (Usuario, Socio, Membresia, etc.). |
| `clases` | Conexión, encriptación y exportación a CSV. |
| `excepciones` | `PersistenciaException` y `ValidacionException`. |
| `pruebas` | Clases auxiliares de prueba. |

## Base de datos

Base `gimnasio_recuperacion_demo` con 5 tablas:

```
socio 1 ──── N membresia 1 ──── N pago N ──── 1 usuario
usuario 1 ──── N bitacora_acceso
```

Todas las tablas tienen llave primaria, llaves foráneas, restricciones `UNIQUE`, `NOT NULL` y `CHECK`, y datos de prueba.

## Cómo ejecutarlo

1. Ejecutar en **MySQL Workbench** el script `GimnasioRecuperacion/sql/recuperacion_gimnasio.sql`.
   > El script elimina y vuelve a crear la base de datos.
2. Abrir `GimnasioRecuperacion/src/main/resources/db.properties` y escribir el usuario y la contraseña de MySQL.
3. Abrir el proyecto `GimnasioRecuperacion` en **NetBeans** y ejecutar **Clean and Build**.
4. Ejecutar la clase `cr.ac.ufidelitas.sc303.sem6.MainLogin`.

## Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@smartfit.cr | Admin123* |
| Usuario | recepcion01@smartfit.cr | Usuario123* |
| Invitado | invitado01@smartfit.cr | Usuario123* |

## Integrantes

| Integrante | Módulo |
|---|---|
| Angelyna Yulith Vargas Cruz | Navegación, roles, administración de usuarios y bitácora |
| Santiago Daniel Espinoza Núñez | Módulo de Socios |
| Sebastián Alejandro Arguedas Mejía | Módulo de Membresías y exportación a CSV |
| Deiver Josué Calderón Ramírez | Base de datos, transacción de pagos y concurrencia |

**Profesor:** Edward Joaquín Jiménez Retana
