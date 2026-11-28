package cr.ac.ufidelitas.sc303.sem6.pruebas;

import cr.ac.ufidelitas.sc303.sem6.clases.ClsEncriptar;
import cr.ac.ufidelitas.sc303.sem6.clases.Conexion;
import cr.ac.ufidelitas.sc303.sem6.dao.RecuperacionMySqlDAO;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PrepararPrueba {

    public static void main(String[] args) {

        String correo = "socio@demo.cr";

        try {
            boolean existe;

            String buscar =
                    "SELECT clave, salt FROM usuario WHERE correo = ?";

            try (Connection con = Conexion.getConnection();
                 PreparedStatement ps = con.prepareStatement(buscar)) {

                ps.setString(1, correo);

                try (ResultSet rs = ps.executeQuery()) {
                    existe = rs.next();

                    if (existe) {
                        String hash = rs.getString("clave");
                        String salt = rs.getString("salt");

                        System.out.println(
                                "La cuenta ya existe. No se modifico."
                        );

                        System.out.println(
                                "Inicial123* coincide: "
                                + ClsEncriptar.verificar(
                                        "Inicial123*", salt, hash)
                        );

                        System.out.println(
                                 "Otra123* coincide: "
                                + ClsEncriptar.verificar(
                                        "Otra123*", salt, hash)
                        );
                    }
                }
            }

            if (existe) {
                return;
            }

            String salt = ClsEncriptar.generarSalt();

            String hash = ClsEncriptar.encriptaSHA256(
                    "Inicial123*", salt
            );

            String insertar =
                    "INSERT INTO usuario "
                    + "(nombre, correo, telefono, rol, activo, "
                    + "observaciones, clave, salt) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            try (Connection con = Conexion.getConnection();
                 PreparedStatement ps =
                         con.prepareStatement(insertar)) {

                ps.setString(1, "Socio de prueba");
                ps.setString(2, correo);
                ps.setString(3, "8888-8888");
                ps.setString(4, "Invitado");
                ps.setBoolean(5, true);
                ps.setString(6, "Cuenta ficticia de prueba");
                ps.setString(7, hash);
                ps.setString(8, salt);

                ps.executeUpdate();
            }

            RecuperacionMySqlDAO repositorio =
                    new RecuperacionMySqlDAO();

            repositorio.configurarPregunta(
                    correo,
                    "Inicial123*",
                    "Cual es tu palabra de recuperacion?",
                    "PruebaGym"
            );

            System.out.println(
                    "Cuenta y pregunta de prueba creadas correctamente."
            );

            System.out.println("Correo: socio@demo.cr");
            System.out.println("Contrasena inicial: Inicial123*");
            System.out.println("Respuesta: PruebaGym");

        } catch (SQLException e) {
            System.out.println(
                    "Error MySQL: " + e.getMessage()
            );

        } catch (PersistenciaException e) {
            System.out.println(
                    "Error de persistencia: " + e.getMessage()
            );

        } catch (ValidacionException e) {
            System.out.println(
                    "Error de validacion: " + e.getMessage()
            );
        }
    }
}