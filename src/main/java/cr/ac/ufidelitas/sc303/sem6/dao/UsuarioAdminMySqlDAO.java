package cr.ac.ufidelitas.sc303.sem6.dao;

import cr.ac.ufidelitas.sc303.sem6.clases.Conexion;
import cr.ac.ufidelitas.sc303.sem6.entidades.EventoBitacora;
import cr.ac.ufidelitas.sc303.sem6.entidades.Rol;
import cr.ac.ufidelitas.sc303.sem6.entidades.UsuarioResumen;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IUsuarioAdminRepositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UsuarioAdminMySqlDAO implements IUsuarioAdminRepositorio {

    @Override
    public List<UsuarioResumen> listar(int idSolicitante, String filtro)
            throws PersistenciaException, ValidacionException {

        boolean hayFiltro = filtro != null && !filtro.trim().isEmpty();

        String sql = "SELECT id, nombre, correo, telefono, observaciones, "
                + "rol, activo FROM usuario"
                + (hayFiltro ? " WHERE nombre LIKE ? OR correo LIKE ?" : "")
                + " ORDER BY nombre, id";

        try (Connection con = Conexion.getConnection()) {

            VerificadorRol.exigirAdministrador(con, idSolicitante);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (hayFiltro) {
                    String patron = "%" + filtro.trim() + "%";
                    ps.setString(1, patron);
                    ps.setString(2, patron);
                }

                List<UsuarioResumen> lista = new ArrayList<>();

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(new UsuarioResumen(
                                rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getString("correo"),
                                rs.getString("telefono"),
                                rs.getString("observaciones"),
                                rs.getString("rol"),
                                rs.getBoolean("activo")
                        ));
                    }
                }
                return lista;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo consultar la lista de usuarios.", e
            );
        }
    }

    @Override
    public void cambiarEstado(int idSolicitante, int idUsuario,
            boolean activo) throws PersistenciaException, ValidacionException {

        if (!activo && idSolicitante == idUsuario) {
            throw new ValidacionException(
                    "No puede desactivar su propia cuenta."
            );
        }

        try (Connection con = Conexion.getConnection()) {

            con.setAutoCommit(false);

            try {
                VerificadorRol.exigirAdministrador(con, idSolicitante);

                String correoAdmin = obtenerCorreo(con, idSolicitante);
                String correo;
                String rol;
                boolean estadoActual;

                // Se bloquea la fila para evitar cambios simultaneos.
                String buscar = "SELECT correo, rol, activo FROM usuario "
                        + "WHERE id = ? FOR UPDATE";

                try (PreparedStatement ps = con.prepareStatement(buscar)) {
                    ps.setInt(1, idUsuario);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ValidacionException(
                                    "El usuario seleccionado ya no existe."
                            );
                        }
                        correo = rs.getString("correo");
                        rol = rs.getString("rol");
                        estadoActual = rs.getBoolean("activo");
                    }
                }

                if (estadoActual == activo) {
                    throw new ValidacionException(
                            "La cuenta ya estaba "
                                    + (activo ? "activa." : "inactiva.")
                    );
                }

                if (!activo && Rol.esAdministrador(rol)
                        && contarOtrosAdminsActivos(con, idUsuario) == 0) {
                    throw new ValidacionException(
                            "No se puede desactivar al ultimo "
                                    + "administrador activo."
                    );
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE usuario SET activo = ? WHERE id = ?")) {
                    ps.setBoolean(1, activo);
                    ps.setInt(2, idUsuario);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO bitacora_acceso "
                        + "(usuario_id, correo, evento, detalle, fecha_hora) "
                        + "VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, idUsuario);
                    ps.setString(2, correo);
                    ps.setString(3, EventoBitacora.CAMBIO_ESTADO);
                    ps.setString(4, (activo ? "Activada" : "Desactivada")
                            + " por " + correoAdmin);
                    ps.setObject(5, LocalDateTime.now());
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException | ValidacionException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo cambiar el estado de la cuenta.", e
            );
        }
    }

    private static String obtenerCorreo(Connection con, int id)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT correo FROM usuario WHERE id = ?")) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("correo") : "";
            }
        }
    }

    private static int contarOtrosAdminsActivos(Connection con, int excluirId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM usuario "
                + "WHERE LOWER(rol) = 'administrador' "
                + "AND activo = TRUE AND id <> ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, excluirId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
