package cr.ac.ufidelitas.sc303.sem6.formularios;

import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IRecuperacionRepositorio;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class FrmRecuperarClave extends JFrame {

    private final IRecuperacionRepositorio repositorio;

    private final JTextField txtCorreo = new JTextField(25);
    private final JTextField txtPregunta = new JTextField(25);

    private final JPasswordField txtRespuesta =
            new JPasswordField(25);

    private final JPasswordField txtNuevaClave =
            new JPasswordField(25);

    private final JPasswordField txtConfirmacion =
            new JPasswordField(25);

    private final JButton btnConsultar =
            new JButton("Consultar pregunta");

    private final JButton btnRestablecer =
            new JButton("Restablecer contrasena");

    private final JButton btnLimpiar =
            new JButton("Limpiar");

    private final JButton btnRegresar =
            new JButton("Regresar");

    private String correoConsultado;
    private String preguntaConsultada;

    public FrmRecuperarClave(IRecuperacionRepositorio repositorio) {
        super("Gimnasio - Recuperacion de contrasena");
        this.repositorio = repositorio;
        construir();
    }

    private void construir() {
        JPanel formulario = new JPanel(new GridBagLayout());

        formulario.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 10, 15)
        );

        GridBagConstraints g = new GridBagConstraints();

        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;

        txtPregunta.setEditable(false);

        agregarFila(formulario, g, 0, "Correo:", txtCorreo);

        g.gridx = 1;
        g.gridy = 1;
        formulario.add(btnConsultar, g);

        agregarFila(
                formulario, g, 2,
                "Pregunta de seguridad:", txtPregunta
        );

        agregarFila(
                formulario, g, 3,
                "Respuesta:", txtRespuesta
        );

        agregarFila(
                formulario, g, 4,
                "Nueva contrasena:", txtNuevaClave
        );

        agregarFila(
                formulario, g, 5,
                "Confirmar contrasena:", txtConfirmacion
        );

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        botones.add(btnRegresar);
        botones.add(btnLimpiar);
        botones.add(btnRestablecer);

        btnConsultar.addActionListener(e -> consultarPregunta());
        btnRestablecer.addActionListener(e -> restablecerClave());
        btnLimpiar.addActionListener(e -> limpiar());
        btnRegresar.addActionListener(e -> dispose());

        btnRestablecer.setEnabled(false);

        add(formulario, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        pack();
        setLocationRelativeTo(null);
    }

    private void agregarFila(
            JPanel panel,
            GridBagConstraints g,
            int fila,
            String etiqueta,
            JComponent control) {

        g.gridx = 0;
        g.gridy = fila;

        panel.add(new JLabel(etiqueta), g);

        g.gridx = 1;
        panel.add(control, g);
    }

    private void consultarPregunta() {
        correoConsultado = null;
        preguntaConsultada = null;

        txtPregunta.setText("");
        txtRespuesta.setText("");
        btnRestablecer.setEnabled(false);

        try {
            String correo = txtCorreo.getText().trim();

            String pregunta = repositorio.obtenerPregunta(correo);

            if (pregunta == null || pregunta.trim().isEmpty()) {
                mostrarAdvertencia(
                        "No se puede recuperar esta cuenta. "
                                + "Revise el correo o configure "
                                + "su pregunta de seguridad."
                );
                return;
            }

            correoConsultado = correo;
            preguntaConsultada = pregunta;

            txtPregunta.setText(pregunta);
            btnRestablecer.setEnabled(true);
            txtRespuesta.requestFocusInWindow();

        } catch (ValidacionException e) {
            mostrarAdvertencia(e.getMessage());

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void restablecerClave() {
        String correo = txtCorreo.getText().trim();

        if (correoConsultado == null
                || !correo.equals(correoConsultado)) {

            mostrarAdvertencia(
                    "Consulte primero la pregunta de este correo."
            );
            return;
        }

        try {
            repositorio.restablecerClave(
                    correo,
                    preguntaConsultada,
                    new String(txtRespuesta.getPassword()),
                    new String(txtNuevaClave.getPassword()),
                    new String(txtConfirmacion.getPassword())
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Contrasena actualizada correctamente. "
                            + "Ya puede iniciar sesion "
                            + "con su nueva contrasena.",
                    "Recuperacion",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiar();
            dispose();

        } catch (ValidacionException e) {
            mostrarAdvertencia(e.getMessage());

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void limpiar() {
        correoConsultado = null;
        preguntaConsultada = null;

        txtCorreo.setText("");
        txtPregunta.setText("");
        txtRespuesta.setText("");
        txtNuevaClave.setText("");
        txtConfirmacion.setText("");

        btnRestablecer.setEnabled(false);
        txtCorreo.requestFocusInWindow();
    }

    private void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Datos invalidos",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Operacion no realizada",
                JOptionPane.ERROR_MESSAGE
        );
    }
}