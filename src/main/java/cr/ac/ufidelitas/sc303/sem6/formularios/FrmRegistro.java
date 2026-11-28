package cr.ac.ufidelitas.sc303.sem6.formularios;

import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IRegistroRepositorio;
import javax.swing.*;
import java.awt.*;

public class FrmRegistro extends JFrame {

    private final IRegistroRepositorio repositorio;

    private final JTextField campoNombre = new JTextField(25);
    private final JTextField campoTelefono = new JTextField(25);
    private final JTextField campoObs = new JTextField(25);
    private final JTextField campoCorreo = new JTextField(25);
    private final JPasswordField campoClave = new JPasswordField(25);
    private final JTextField campoPregunta = new JTextField(25);
    private final JTextField campoRespuesta = new JTextField(25);

    private final JButton botonGuardar = new JButton("Guardar");
    private final JButton botonLimpiar = new JButton("Limpiar");
    private final JButton botonVolver = new JButton("Regresar");

    public FrmRegistro(IRegistroRepositorio repositorio) {
        super("Registro");
        this.repositorio = repositorio;
        construir();
    }

    private void construir() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;

        agregarFila(formulario, g, 0, "1. Nombre completo:", campoNombre);
        agregarFila(formulario, g, 1, "2. Teléfono:", campoTelefono);
        agregarFila(formulario, g, 2, "3. Tipo de membresia:", campoObs);
        agregarFila(formulario, g, 3, "4. Correo electrónico:", campoCorreo);
        agregarFila(formulario, g, 4, "5. Contraseña:", campoClave);
        agregarFila(formulario, g, 5, "6. Pregunta de seguridad:", campoPregunta);
        agregarFila(formulario, g, 6, "7. Respuesta de seguridad:", campoRespuesta);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(botonVolver);
        botones.add(botonLimpiar);
        botones.add(botonGuardar);

        botonGuardar.addActionListener(e -> guardarDatos());
        botonLimpiar.addActionListener(e -> limpiarFormulario());
        botonVolver.addActionListener(e -> dispose()); 

        add(formulario, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private void agregarFila(JPanel panel, GridBagConstraints g, int fila, String etiqueta, JComponent control) {
        g.gridx = 0;
        g.gridy = fila;
        panel.add(new JLabel(etiqueta), g);
        g.gridx = 1;
        panel.add(control, g);
    }

    private void guardarDatos() {
        try {
            repositorio.registrarUsuario(
                    campoNombre.getText(),
                    campoTelefono.getText(),
                    campoObs.getText(),
                    campoCorreo.getText(),
                    new String(campoClave.getPassword()),
                    campoPregunta.getText(),
                    campoRespuesta.getText()
            );

            JOptionPane.showMessageDialog(this, "Usuario guardado.");
            dispose(); 

        } catch (ValidacionException e) {
            JOptionPane.showMessageDialog(this, "Error : " + e.getMessage());
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, "No se pudo registrar el usuario en la base de datos. " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        campoNombre.setText("");
        campoTelefono.setText("");
        campoObs.setText("");
        campoCorreo.setText("");
        campoClave.setText("");
        campoPregunta.setText("");
        campoRespuesta.setText("");
        campoNombre.requestFocusInWindow();
    }
}