package cr.ac.ufidelitas.sc303.sem6.pruebas;

import cr.ac.ufidelitas.sc303.sem6.clases.ClsEncriptar;
import cr.ac.ufidelitas.sc303.sem6.clases.Conexion;
import cr.ac.ufidelitas.sc303.sem6.dao.RecuperacionMySqlDAO;
import cr.ac.ufidelitas.sc303.sem6.entidades.Rol;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Herramienta auxiliar (no es la entrada del sistema).
 *
 * Sin argumentos: crea admin@smartfit.cr / Admin123* si no existe.
 * Con un correo como argumento: convierte esa cuenta en Administrador
 * (y la deja activa) sin tocar su clave.
 */
public class PrepararAdmin {

    public static void main(String[] args) {

        String correo = args.length > 0 && !args[0].trim().isEmpty()
                ? args[0].trim() : "admin@smartfit.cr";

        try (Connection con = Conexion.getConnection()) {

            boolean existe;

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM usuario WHERE correo = ?")) {
                ps.setString(1, correo);
                try (ResultSet rs = ps.executeQuery()) {
                    existe = rs.next();
                }
            }

            if (existe) {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE usuario SET rol = ?, activo = TRUE "
                        + "WHERE correo = ?")) {
                    ps.setString(1, Rol.ADMINISTRADOR);
                    ps.setString(2, correo);
                    ps.executeUpdate();
                }
                System.out.println(correo + " ahora es Administrador.");
                return;
            }

            String salt = ClsEncriptar.generarSalt();
            String hash = ClsEncriptar.encriptaSHA256("Admin123*", salt);

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO usuario (nombre, correo, telefono, rol, "
                    + "activo, observaciones, clave, salt) "
                    + "VALUES (?, ?, ?, ?, TRUE, ?, ?, ?)")) {
                ps.setString(1, "Administrador SmartFit");
                ps.setString(2, correo);
                ps.setString(3, "0000-0000");
                ps.setString(4, Rol.ADMINISTRADOR);
                ps.setString(5, "Cuenta administrativa de prueba");
                ps.setString(6, hash);
                ps.setString(7, salt);
                ps.executeUpdate();
            }

            new RecuperacionMySqlDAO().configurarPregunta(
                    correo,
                    "Admin123*",
                    "Cual es tu palabra de recuperacion?",
                    "AdminGym"
            );

            System.out.println("Administrador creado.");
            System.out.println("Correo: " + correo);
            System.out.println("Contrasena inicial: Admin123*");
            System.out.println("Respuesta de seguridad: AdminGym");

        } catch (SQLException e) {
            System.out.println("Error MySQL: " + e.getMessage());
        } catch (PersistenciaException e) {
            System.out.println("Error de persistencia: " + e.getMessage());
        } catch (ValidacionException e) {
            System.out.println("Error de validacion: " + e.getMessage());
        }
    }
}
