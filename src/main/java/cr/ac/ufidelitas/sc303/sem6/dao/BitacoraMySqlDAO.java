package cr.ac.ufidelitas.sc303.sem6.dao;

import cr.ac.ufidelitas.sc303.sem6.clases.Conexion;
import cr.ac.ufidelitas.sc303.sem6.entidades.RegistroBitacora;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IBitacoraRepositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BitacoraMySqlDAO implements IBitacoraRepositorio {

    private static final int MAX_LIMITE = 1000;

    @Override
    public void registrar(Integer usuarioId, String correo, String evento,
            String detalle) throws PersistenciaException {

        String sql = "INSERT INTO bitacora_acceso "
                + "(usuario_id, correo, evento, detalle, fecha_hora) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (usuarioId == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, usuarioId);
            }

            ps.setString(2, recortar(correo, 150));
            ps.setString(3, evento);
            ps.setString(4, recortar(detalle, 200));
            // La hora se toma en Java para no depender de la zona
            // horaria configurada en el servidor MySQL.
            ps.setObject(5, LocalDateTime.now());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar el evento en la bitacora.", e
            );
        }
    }

    @Override
    public List<RegistroBitacora> consultar(int idSolicitante,
            String filtroCorreo, String evento, int limite)
            throws PersistenciaException, ValidacionException {

        int tope = Math.max(1, Math.min(limite, MAX_LIMITE));

        StringBuilder sql = new StringBuilder(
                "SELECT id, usuario_id, correo, evento, detalle, fecha_hora "
                + "FROM bitacora_acceso WHERE 1 = 1"
        );

        boolean hayCorreo = filtroCorreo != null
                && !filtroCorreo.trim().isEmpty();
        boolean hayEvento = evento != null && !evento.trim().isEmpty();

        if (hayCorreo) {
            sql.append(" AND correo LIKE ?");
        }
        if (hayEvento) {
            sql.append(" AND evento = ?");
        }
        sql.append(" ORDER BY fecha_hora DESC, id DESC LIMIT ?");

        try (Connection con = Conexion.getConnection()) {

            VerificadorRol.exigirAdministrador(con, idSolicitante);

            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                int i = 1;
                if (hayCorreo) {
                    ps.setString(i++, "%" + filtroCorreo.trim() + "%");
                }
                if (hayEvento) {
                    ps.setString(i++, evento.trim());
                }
                ps.setInt(i, tope);

                List<RegistroBitacora> lista = new ArrayList<>();

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int uid = rs.getInt("usuario_id");
                        Integer usuarioId = rs.wasNull() ? null : uid;

                        lista.add(new RegistroBitacora(
                                rs.getLong("id"),
                                usuarioId,
                                rs.getString("correo"),
                                rs.getString("evento"),
                                rs.getString("detalle"),
                                rs.getObject("fecha_hora", LocalDateTime.class)
                        ));
                    }
                }
                return lista;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo consultar la bitacora de accesos.", e
            );
        }
    }

    private static String recortar(String texto, int max) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= max ? texto : texto.substring(0, max);
    }
}
