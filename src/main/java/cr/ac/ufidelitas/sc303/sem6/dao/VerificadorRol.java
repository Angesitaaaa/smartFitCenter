package cr.ac.ufidelitas.sc303.sem6.dao;

import cr.ac.ufidelitas.sc303.sem6.entidades.Rol;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Comprobacion de permisos en la capa de datos (no solo en el menu). */
final class VerificadorRol {

    private VerificadorRol() {
    }

    static void exigirAdministrador(Connection con, int idSolicitante)
            throws SQLException, ValidacionException {

        String sql = "SELECT rol FROM usuario WHERE id = ? AND activo = TRUE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSolicitante);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !Rol.esAdministrador(rs.getString("rol"))) {
                    throw new ValidacionException(
                            "No tiene permisos de administrador "
                                    + "para esta operacion."
                    );
                }
            }
        }
    }
}
