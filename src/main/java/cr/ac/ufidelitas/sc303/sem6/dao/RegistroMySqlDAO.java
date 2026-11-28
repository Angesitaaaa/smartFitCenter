package cr.ac.ufidelitas.sc303.sem6.dao;

import cr.ac.ufidelitas.sc303.sem6.clases.ClsEncriptar;
import cr.ac.ufidelitas.sc303.sem6.clases.Conexion;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IRegistroRepositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class RegistroMySqlDAO implements IRegistroRepositorio {

    private static final String PATRON_CORREO =
            "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    @Override
    public void registrarUsuario(
            String nombre,
            String telefono,
            String observaciones,
            String correo,
            String clave,
            String pregunta,
            String respuesta)
            throws PersistenciaException, ValidacionException {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException(
                    "Digite el nombre completo."
            );
        }

        if (nombre.trim().length() > 100) {
            throw new ValidacionException(
                    "El nombre admite hasta 100 caracteres."
            );
        }

        if (telefono == null || telefono.trim().isEmpty()) {
            throw new ValidacionException(
                    "Digite el telefono."
            );
        }

        if (telefono.trim().length() > 20) {
            throw new ValidacionException(
                    "El telefono admite hasta 20 caracteres."
            );
        }

        if (observaciones == null
                || observaciones.trim().isEmpty()) {

            throw new ValidacionException(
                    "Digite el tipo de membresia."
            );
        }

        if (observaciones.trim().length() > 500) {
            throw new ValidacionException(
                    "El tipo de membresia admite hasta 500 caracteres."
            );
        }

        if (correo == null || correo.trim().isEmpty()) {
            throw new ValidacionException(
                    "Digite el correo electronico."
            );
        }

        String correoLimpio = correo.trim();

        if (correoLimpio.length() > 150
                || !correoLimpio.matches(PATRON_CORREO)) {

            throw new ValidacionException(
                    "Digite un correo electronico valido "
                            + "de hasta 150 caracteres."
            );
        }

        if (clave == null || clave.length() < 8) {
            throw new ValidacionException(
                    "La contrasena debe tener al menos 8 caracteres."
            );
        }

        if (pregunta == null || pregunta.trim().isEmpty()
                || pregunta.trim().length() > 150) {

            throw new ValidacionException(
                    "La pregunta debe tener entre 1 y 150 caracteres."
            );
        }

        if (respuesta == null || respuesta.trim().isEmpty()
                || respuesta.trim().length() > 200) {

            throw new ValidacionException(
                    "La respuesta debe tener entre 1 y 200 caracteres."
            );
        }

        String consulta =
                "SELECT id FROM usuario WHERE correo = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(consulta)) {

            ps.setString(1, correoLimpio);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new ValidacionException(
                            "Ya existe un usuario con ese correo."
                    );
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo verificar el correo.",
                    e
            );
        }

        String salt = ClsEncriptar.generarSalt();

        String hash = ClsEncriptar.encriptaSHA256(
                clave,
                salt
        );

        String saltRespuesta = ClsEncriptar.generarSalt();

        String hashRespuesta = ClsEncriptar.encriptaSHA256(
                respuesta.trim(),
                saltRespuesta
        );

        String insertar =
                "INSERT INTO usuario "
                + "(nombre, correo, telefono, observaciones, "
                + "rol, activo, clave, salt, pregunta_seguridad, "
                + "respuesta_hash, respuesta_salt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(insertar)) {

            ps.setString(1, nombre.trim());
            ps.setString(2, correoLimpio);
            ps.setString(3, telefono.trim());
            ps.setString(4, observaciones.trim());
            ps.setString(5, "Usuario");
            ps.setBoolean(6, true);
            ps.setString(7, hash);
            ps.setString(8, salt);
            ps.setString(9, pregunta.trim());
            ps.setString(10, hashRespuesta);
            ps.setString(11, saltRespuesta);

            int filas = ps.executeUpdate();

            if (filas != 1) {
                throw new PersistenciaException(
                        "No se pudo confirmar el registro del usuario."
                );
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "El registro incumple una restriccion de la base. "
                            + "Compruebe si el correo ya existe.",
                    e
            );

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar el usuario.",
                    e
            );
        }
    }
}