package cr.ac.ufidelitas.sc303.sem6.formularios;

import cr.ac.ufidelitas.sc303.sem6.entidades.Usuario;
import cr.ac.ufidelitas.sc303.sem6.puertos.IBitacoraRepositorio;
import cr.ac.ufidelitas.sc303.sem6.puertos.IUsuarioAdminRepositorio;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/** Administracion de usuarios y bitacora de accesos (solo Administrador). */
public class FrmAdministracion extends JFrame {

    public static final int TAB_USUARIOS = 0;
    public static final int TAB_BITACORA = 1;

    private final JTabbedPane pestanas = new JTabbedPane();
    private final PnlGestionUsuarios pnlUsuarios;
    private final PnlBitacora pnlBitacora;

    public FrmAdministracion(Usuario administrador,
            IUsuarioAdminRepositorio usuarios,
            IBitacoraRepositorio bitacora) {

        super("Gimnasio - Administración");

        pnlUsuarios = new PnlGestionUsuarios(administrador, usuarios);
        pnlBitacora = new PnlBitacora(administrador, bitacora);

        pestanas.addTab("Usuarios", pnlUsuarios);
        pestanas.addTab("Bitácora de accesos", pnlBitacora);

        // Al cambiar de pestana se refresca para ver datos actuales.
        pestanas.addChangeListener(e -> {
            if (pestanas.getSelectedIndex() == TAB_BITACORA) {
                pnlBitacora.cargar();
            } else {
                pnlUsuarios.cargar();
            }
        });

        add(pestanas);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 480);
        setLocationRelativeTo(null);
    }

    public void mostrarPestana(int indice) {
        pestanas.setSelectedIndex(indice);
        setVisible(true);
        setState(NORMAL);
        toFront();
    }
}
