package cr.ac.ufidelitas.sc303.sem6.clases;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Conexion {

    private static final Properties CONFIG = cargarConfiguracion();

    private Conexion() {
    }

    private static Properties cargarConfiguracion() {
        Properties p = new Properties();

        try (InputStream in =
                Conexion.class.getResourceAsStream("/db.properties")) {

            if (in != null) {
                p.load(in);
            }

        } catch (IOException e) {
            System.err.println(
                    "No se pudo leer db.properties: " + e.getMessage()
            );
        }

        return p;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.usuario"),
                CONFIG.getProperty("db.clave")
        );
    }

    public static boolean estaDisponible() {
        try (Connection con = getConnection()) {
            return con.isValid(2);

        } catch (SQLException e) {
            return false;
        }
    }
}