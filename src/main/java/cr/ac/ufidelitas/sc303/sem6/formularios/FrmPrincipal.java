package cr.ac.ufidelitas.sc303.sem6.formularios;

import cr.ac.ufidelitas.sc303.sem6.entidades.Usuario;
import cr.ac.ufidelitas.sc303.sem6.puertos.IBitacoraRepositorio;
import cr.ac.ufidelitas.sc303.sem6.puertos.IUsuarioAdminRepositorio;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Ventana principal. El menu se arma segun el rol: el Administrador ve
 * ademas el menu "Administración"; el usuario regular no.
 */
public class FrmPrincipal extends JFrame {

    private final Usuario usuario;
    private final IUsuarioAdminRepositorio usuarios;
    private final IBitacoraRepositorio bitacora;
    private final Runnable alCerrarSesion;
    private final Runnable alSalir;

    private FrmAdministracion frmAdministracion;

    /**
     * @param alCerrarSesion accion tras cerrar sesion (volver al login)
     * @param alSalir        accion al cerrar la ventana (salir del sistema)
     */
    public FrmPrincipal(Usuario usuario,
            IUsuarioAdminRepositorio usuarios,
            IBitacoraRepositorio bitacora,
            Runnable alCerrarSesion,
            Runnable alSalir) {

        super("Gimnasio - Sistema");
        this.usuario = usuario;
        this.usuarios = usuarios;
        this.bitacora = bitacora;
        this.alCerrarSesion = alCerrarSesion;
        this.alSalir = alSalir;
        construir();
    }

    private void construir() {
        setJMenuBar(crearMenu());

        JLabel lblBienvenida = new JLabel(
                "Bienvenido, " + usuario.getNombre(),
                SwingConstants.CENTER
        );
        lblBienvenida.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel datos = new JPanel(new GridLayout(3, 1, 0, 6));
        datos.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));
        datos.add(lblBienvenida);
        datos.add(new JLabel("Correo: " + usuario.getCorreo(),
                SwingConstants.CENTER));
        datos.add(new JLabel("Rol: " + usuario.getRol(),
                SwingConstants.CENTER));

        JLabel estado = new JLabel(
                " Sesión: " + usuario.getCorreo()
                        + "  |  Rol: " + usuario.getRol()
        );
        estado.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        add(datos, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        setSize(640, 340);
        setLocationRelativeTo(null);
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu mnuSistema = new JMenu("Sistema");
        JMenuItem itmCerrar = new JMenuItem("Cerrar sesión");
        JMenuItem itmSalir = new JMenuItem("Salir");
        itmCerrar.addActionListener(e -> cerrarSesion());
        itmSalir.addActionListener(e -> salir());
        mnuSistema.add(itmCerrar);
        mnuSistema.addSeparator();
        mnuSistema.add(itmSalir);
        barra.add(mnuSistema);

        // Los demas modulos del proyecto se agregan aqui, como nuevos
        // menus, decidiendo por usuario.esAdministrador() si aplica.

        if (usuario.esAdministrador()) {
            JMenu mnuAdmin = new JMenu("Administración");
            JMenuItem itmUsuarios = new JMenuItem("Usuarios");
            JMenuItem itmBitacora = new JMenuItem("Bitácora de accesos");
            itmUsuarios.addActionListener(
                    e -> abrirAdministracion(FrmAdministracion.TAB_USUARIOS));
            itmBitacora.addActionListener(
                    e -> abrirAdministracion(FrmAdministracion.TAB_BITACORA));
            mnuAdmin.add(itmUsuarios);
            mnuAdmin.add(itmBitacora);
            barra.add(mnuAdmin);
        }

        JMenu mnuAyuda = new JMenu("Ayuda");
        JMenuItem itmAcerca = new JMenuItem("Acerca de");
        itmAcerca.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "SmartFit Center\nSistema de gestión de usuarios y acceso.",
                "Acerca de",
                JOptionPane.INFORMATION_MESSAGE
        ));
        mnuAyuda.add(itmAcerca);
        barra.add(mnuAyuda);

        return barra;
    }

    private void abrirAdministracion(int pestana) {
        if (!usuario.esAdministrador()) {
            return;
        }

        if (frmAdministracion == null || !frmAdministracion.isDisplayable()) {
            frmAdministracion =
                    new FrmAdministracion(usuario, usuarios, bitacora);
        }
        frmAdministracion.mostrarPestana(pestana);
    }

    private void cerrarVentanasHijas() {
        if (frmAdministracion != null) {
            frmAdministracion.dispose();
        }
    }

    private void cerrarSesion() {
        cerrarVentanasHijas();
        dispose();
        alCerrarSesion.run();
    }

    private void salir() {
        int r = JOptionPane.showConfirmDialog(
                this,
                "¿Desea salir del sistema?",
                "Salir",
                JOptionPane.YES_NO_OPTION
        );

        if (r == JOptionPane.YES_OPTION) {
            cerrarVentanasHijas();
            dispose();
            alSalir.run();
        }
    }
}
