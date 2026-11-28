package cr.ac.ufidelitas.sc303.sem6.dao;

import cr.ac.ufidelitas.sc303.sem6.clases.ClsEncriptar;
import cr.ac.ufidelitas.sc303.sem6.clases.Conexion;
import cr.ac.ufidelitas.sc303.sem6.entidades.EventoBitacora;
import cr.ac.ufidelitas.sc303.sem6.entidades.Usuario;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IAutenticacionRepositorio;
import cr.ac.ufidelitas.sc303.sem6.puertos.IBitacoraRepositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AutenticacionMySqlDAO implements IAutenticacionRepositorio {

    private static final String PATRON_CORREO =
            "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private final IBitacoraRepositorio bitacora;

    /** @param bitacora donde se registra cada intento de acceso */
    public AutenticacionMySqlDAO(IBitacoraRepositorio bitacora) {
        this.bitacora = bitacora;
    }

    @Override
    public Usuario autenticar(String correo, String clave)
            throws PersistenciaException, ValidacionException {

        if (correo == null || correo.trim().isEmpty()
                || clave == null || clave.isEmpty()) {

            throw new ValidacionException(
                    "Digite el correo y la contrasena."
            );
        }

        String correoLimpio = correo.trim();

        if (!correoLimpio.matches(PATRON_CORREO)) {
            throw new ValidacionException(
                    "Digite un correo electronico valido."
            );
        }

        // Se consulta sin filtrar por activo para poder dejar en la
        // bitacora el motivo real; hacia el usuario la respuesta es la misma.
        String sql = "SELECT id, nombre, correo, telefono, rol, activo, "
                + "clave, salt FROM usuario WHERE correo = ?";

        Usuario resultado = null;
        Integer idRegistrado = null;
        String evento = EventoBitacora.LOGIN_FALLIDO;
        String detalle;

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correoLimpio);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    detalle = "Correo no registrado";

                } else {
                    idRegistrado = rs.getInt("id");

                    if (!rs.getBoolean("activo")) {
                        detalle = "Cuenta inactiva";

                    } else if (!ClsEncriptar.verificar(
                            clave,
                            rs.getString("salt"),
                            rs.getString("clave"))) {
                        detalle = "Contrasena incorrecta";

                    } else {
                        evento = EventoBitacora.LOGIN_OK;
                        detalle = "Inicio de sesion correcto";
                        resultado = new Usuario(
                                rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getString("correo"),
                                rs.getString("telefono"),
                                rs.getString("rol")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo conectar con la base de datos "
                            + "para iniciar sesion.",
                    e
            );
        }

        registrarEnBitacora(idRegistrado, correoLimpio, evento, detalle);
        return resultado;
    }

    /** Un fallo al escribir la bitacora no debe impedir el acceso. */
    private void registrarEnBitacora(Integer id, String correo,
            String evento, String detalle) {
        try {
            bitacora.registrar(id, correo, evento, detalle);
        } catch (PersistenciaException e) {
            System.err.println("Bitacora no disponible: " + e.getMessage());
        }
    }
}
