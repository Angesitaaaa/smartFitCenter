package cr.ac.ufidelitas.sc303.sem6.formularios;

import cr.ac.ufidelitas.sc303.sem6.entidades.Usuario;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IAutenticacionRepositorio;
import cr.ac.ufidelitas.sc303.sem6.puertos.IRecuperacionRepositorio;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class FrmLogin extends JFrame {

    private final IAutenticacionRepositorio autenticacion;
    private final IRecuperacionRepositorio recuperacion;
    private final Consumer<Usuario> alIngresar;
    private final Runnable alRegistrar;

    private final JTextField txtCorreo = new JTextField(22);
    private final JPasswordField txtClave = new JPasswordField(22);

    private final JButton btnIngresar = new JButton("Iniciar sesión");
    private final JButton btnOlvido =
            new JButton("¿Olvidó su contraseña?");
    private final JButton btnRegistrar = new JButton("Registrarse");

    /**
     * @param autenticacion repositorio que valida las credenciales
     * @param recuperacion  repositorio del modulo de recuperacion
     * @param alIngresar    accion al autenticar (abrir el sistema)
     * @param alRegistrar   accion del boton Registrarse; puede ser null
     *                      mientras el formulario de registro no exista
     */
    public FrmLogin(
            IAutenticacionRepositorio autenticacion,
            IRecuperacionRepositorio recuperacion,
            Consumer<Usuario> alIngresar,
            Runnable alRegistrar) {

        super("Gimnasio - Inicio de sesión");
        this.autenticacion = autenticacion;
        this.recuperacion = recuperacion;
        this.alIngresar = alIngresar;
        this.alRegistrar = alRegistrar;
        construir();
    }

    private void construir() {
        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        GridBagConstraints g = new GridBagConstraints();

        g.insets = new Insets(5, 4, 5, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel(
                "Gimnasio - Iniciar sesión", SwingConstants.CENTER
        );
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));

        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        panel.add(titulo, g);

        g.gridwidth = 1;
        agregarFila(panel, g, 1, "Correo electrónico:", txtCorreo);
        agregarFila(panel, g, 2, "Contraseña:", txtClave);

        g.gridx = 0;
        g.gridwidth = 2;

        g.gridy = 3;
        panel.add(btnIngresar, g);

        g.gridy = 4;
        panel.add(btnOlvido, g);

        g.gridy = 5;
        panel.add(btnRegistrar, g);

        btnIngresar.addActionListener(e -> iniciarSesion());
        btnOlvido.addActionListener(e -> abrirRecuperacion());
        btnRegistrar.addActionListener(e -> abrirRegistro());

        getRootPane().setDefaultButton(btnIngresar);

        setContentPane(panel);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        pack();
        setLocationRelativeTo(null);
    }

    private void agregarFila(
            JPanel panel,
            GridBagConstraints g,
            int fila,
            String etiqueta,
            java.awt.Component control) {

        g.gridx = 0;
        g.gridy = fila;
        panel.add(new JLabel(etiqueta), g);

        g.gridx = 1;
        panel.add(control, g);
    }

    private void iniciarSesion() {
        try {
            Usuario usuario = autenticacion.autenticar(
                    txtCorreo.getText(),
                    new String(txtClave.getPassword())
            );

            if (usuario == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Correo o contraseña incorrectos.",
                        "Acceso denegado",
                        JOptionPane.ERROR_MESSAGE
                );

                txtClave.setText("");
                txtClave.requestFocusInWindow();
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "¡Bienvenido, " + usuario.getNombre() + "!",
                    "Acceso concedido",
                    JOptionPane.INFORMATION_MESSAGE
            );

            txtClave.setText("");
            dispose();
            alIngresar.accept(usuario);

        } catch (ValidacionException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Operación no realizada",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void abrirRecuperacion() {
        new FrmRecuperarClave(recuperacion).setVisible(true);
    }

    private void abrirRegistro() {
        if (alRegistrar == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "El formulario de registro todavía no está "
                            + "integrado al sistema.",
                    "Registro",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        alRegistrar.run();
    }
}
