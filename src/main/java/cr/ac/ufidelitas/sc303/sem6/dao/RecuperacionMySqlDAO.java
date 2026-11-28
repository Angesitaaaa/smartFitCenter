package cr.ac.ufidelitas.sc303.sem6.dao;

import cr.ac.ufidelitas.sc303.sem6.clases.ClsEncriptar;
import cr.ac.ufidelitas.sc303.sem6.clases.Conexion;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IRecuperacionRepositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RecuperacionMySqlDAO
        implements IRecuperacionRepositorio {

    private void validarCorreo(String correo)
            throws ValidacionException {

        if (correo == null || correo.trim().isEmpty()) {
            throw new ValidacionException(
                    "Digite el correo electronico."
            );
        }
    }

    @Override
    public String obtenerPregunta(String correo)
            throws PersistenciaException, ValidacionException {

        validarCorreo(correo);

        String sql = "SELECT pregunta_seguridad FROM usuario "
                + "WHERE correo = ? AND activo = TRUE "
                + "AND respuesta_hash IS NOT NULL "
                + "AND respuesta_salt IS NOT NULL";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("pregunta_seguridad");
                }

                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo consultar la pregunta de seguridad.",
                    e
            );
        }
    }

    @Override
    public void configurarPregunta(
            String correo,
            String claveActual,
            String pregunta,
            String respuesta)
            throws PersistenciaException, ValidacionException {

        validarCorreo(correo);

        if (claveActual == null || claveActual.isEmpty()) {
            throw new ValidacionException(
                    "Digite la contrasena actual."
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

        String claveGuardada;
        String saltGuardado;

        String buscar = "SELECT clave, salt FROM usuario "
                + "WHERE correo = ? AND activo = TRUE";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(buscar)) {

            ps.setString(1, correo.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new PersistenciaException(
                            "No se pudo verificar la cuenta "
                                    + "y su contrasena."
                    );
                }

                claveGuardada = rs.getString("clave");
                saltGuardado = rs.getString("salt");
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo consultar la cuenta.",
                    e
            );
        }

        if (!ClsEncriptar.verificar(
                claveActual,
                saltGuardado,
                claveGuardada)) {

            throw new PersistenciaException(
                    "No se pudo verificar la cuenta "
                            + "y su contrasena."
            );
        }

        String saltRespuesta = ClsEncriptar.generarSalt();

        String hashRespuesta = ClsEncriptar.encriptaSHA256(
                respuesta.trim(),
                saltRespuesta
        );

        String actualizar =
                "UPDATE usuario SET pregunta_seguridad = ?, "
                + "respuesta_hash = ?, respuesta_salt = ? "
                + "WHERE correo = ? AND clave = ? AND salt = ? "
                + "AND activo = TRUE";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(actualizar)) {

            ps.setString(1, pregunta.trim());
            ps.setString(2, hashRespuesta);
            ps.setString(3, saltRespuesta);
            ps.setString(4, correo.trim());
            ps.setString(5, claveGuardada);
            ps.setString(6, saltGuardado);

            int filas = ps.executeUpdate();

            if (filas != 1) {
                throw new PersistenciaException(
                        "La cuenta cambio. Verifique sus datos "
                                + "e intente nuevamente."
                );
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar la pregunta de seguridad.",
                    e
            );
        }
    }

    @Override
    public void restablecerClave(
            String correo,
            String preguntaEsperada,
            String respuesta,
            String nuevaClave,
            String confirmacion)
            throws PersistenciaException, ValidacionException {

        validarCorreo(correo);

        if (preguntaEsperada == null
                || preguntaEsperada.trim().isEmpty()) {

            throw new ValidacionException(
                    "Consulte primero la pregunta de seguridad."
            );
        }

        if (respuesta == null || respuesta.trim().isEmpty()
                || respuesta.trim().length() > 200) {

            throw new ValidacionException(
                    "Digite una respuesta valida."
            );
        }

        if (nuevaClave == null || nuevaClave.length() < 8) {
            throw new ValidacionException(
                    "La contrasena debe tener al menos 8 caracteres."
            );
        }

        if (!nuevaClave.equals(confirmacion)) {
            throw new ValidacionException(
                    "Las contrasenas no coinciden."
            );
        }

        String preguntaGuardada;
        String respuestaHash;
        String respuestaSalt;
        String claveAnterior;
        String saltAnterior;

        String buscar =
                "SELECT pregunta_seguridad, respuesta_hash, "
                + "respuesta_salt, clave, salt FROM usuario "
                + "WHERE correo = ? AND activo = TRUE";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(buscar)) {

            ps.setString(1, correo.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new PersistenciaException(
                            "No se pudo verificar la cuenta "
                                    + "y la respuesta."
                    );
                }

                preguntaGuardada =
                        rs.getString("pregunta_seguridad");

                respuestaHash = rs.getString("respuesta_hash");
                respuestaSalt = rs.getString("respuesta_salt");
                claveAnterior = rs.getString("clave");
                saltAnterior = rs.getString("salt");
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron consultar "
                            + "los datos de recuperacion.",
                    e
            );
        }

        if (preguntaGuardada == null
                || respuestaHash == null
                || respuestaSalt == null
                || !preguntaGuardada.equals(preguntaEsperada)
                || !ClsEncriptar.verificar(
                        respuesta.trim(),
                        respuestaSalt,
                        respuestaHash)) {

            throw new PersistenciaException(
                    "No se pudo verificar la cuenta "
                            + "y la respuesta."
            );
        }

        String nuevoSalt = ClsEncriptar.generarSalt();

        String nuevoHash = ClsEncriptar.encriptaSHA256(
                nuevaClave,
                nuevoSalt
        );

        String actualizar =
                "UPDATE usuario SET clave = ?, salt = ? "
                + "WHERE correo = ? AND clave = ? AND salt = ? "
                + "AND respuesta_hash = ? AND respuesta_salt = ? "
                + "AND pregunta_seguridad = ? AND activo = TRUE";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(actualizar)) {

            ps.setString(1, nuevoHash);
            ps.setString(2, nuevoSalt);
            ps.setString(3, correo.trim());
            ps.setString(4, claveAnterior);
            ps.setString(5, saltAnterior);
            ps.setString(6, respuestaHash);
            ps.setString(7, respuestaSalt);
            ps.setString(8, preguntaGuardada);

            int filas = ps.executeUpdate();

            if (filas != 1) {
                throw new PersistenciaException(
                        "La cuenta cambio. Consulte la pregunta "
                                + "e intente nuevamente."
                );
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo restablecer la contrasena.",
                    e
            );
        }
    }
}