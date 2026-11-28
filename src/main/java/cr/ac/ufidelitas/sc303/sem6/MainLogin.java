package cr.ac.ufidelitas.sc303.sem6;

import cr.ac.ufidelitas.sc303.sem6.dao.AutenticacionMySqlDAO;
import cr.ac.ufidelitas.sc303.sem6.dao.BitacoraMySqlDAO;
import cr.ac.ufidelitas.sc303.sem6.dao.RecuperacionMySqlDAO;
import cr.ac.ufidelitas.sc303.sem6.dao.RegistroMySqlDAO;
import cr.ac.ufidelitas.sc303.sem6.dao.UsuarioAdminMySqlDAO;
import cr.ac.ufidelitas.sc303.sem6.entidades.EventoBitacora;
import cr.ac.ufidelitas.sc303.sem6.entidades.Usuario;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.formularios.FrmLogin;
import cr.ac.ufidelitas.sc303.sem6.formularios.FrmPrincipal;
import cr.ac.ufidelitas.sc303.sem6.formularios.FrmRegistro;
import cr.ac.ufidelitas.sc303.sem6.puertos.IAutenticacionRepositorio;
import cr.ac.ufidelitas.sc303.sem6.puertos.IBitacoraRepositorio;
import cr.ac.ufidelitas.sc303.sem6.puertos.IRecuperacionRepositorio;
import cr.ac.ufidelitas.sc303.sem6.puertos.IUsuarioAdminRepositorio;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto de entrada del sistema: abre el inicio de sesion. */
public class MainLogin {

    private static final IBitacoraRepositorio BITACORA =
            new BitacoraMySqlDAO();

    private static final IUsuarioAdminRepositorio USUARIOS =
            new UsuarioAdminMySqlDAO();

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception ignorada) {
            // Se usa el aspecto por defecto de Swing.
        }

        SwingUtilities.invokeLater(MainLogin::mostrarLogin);
    }

    static void mostrarLogin() {
        IAutenticacionRepositorio autenticacion =
                new AutenticacionMySqlDAO(BITACORA);

        IRecuperacionRepositorio recuperacion =
                new RecuperacionMySqlDAO();

        new FrmLogin(
                autenticacion,
                recuperacion,
                MainLogin::mostrarPrincipal,
                () -> new FrmRegistro(new RegistroMySqlDAO()).setVisible(true)
        ).setVisible(true);
    }

    static void mostrarPrincipal(Usuario usuario) {
        new FrmPrincipal(
                usuario,
                USUARIOS,
                BITACORA,
                () -> {
                    registrarLogout(usuario, "Cierre de sesion");
                    mostrarLogin();
                },
                () -> {
                    registrarLogout(usuario, "Salida del sistema");
                    System.exit(0);
                }
        ).setVisible(true);
    }

    private static void registrarLogout(Usuario usuario, String detalle) {
        try {
            BITACORA.registrar(
                    usuario.getId(),
                    usuario.getCorreo(),
                    EventoBitacora.LOGOUT,
                    detalle
            );
        } catch (PersistenciaException e) {
            System.err.println("Bitacora no disponible: " + e.getMessage());
        }
    }
}
