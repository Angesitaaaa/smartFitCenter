package cr.ac.ufidelitas.sc303.sem6.formularios;

import cr.ac.ufidelitas.sc303.sem6.entidades.Usuario;
import cr.ac.ufidelitas.sc303.sem6.entidades.UsuarioResumen;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IUsuarioAdminRepositorio;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Pestana para ver, activar y desactivar usuarios. */
public class PnlGestionUsuarios extends JPanel {

    private static final String[] COLUMNAS = {
        "ID", "Nombre", "Correo", "Teléfono", "Membresía", "Rol", "Estado"
    };

    private final Usuario administrador;
    private final IUsuarioAdminRepositorio repositorio;

    private final List<UsuarioResumen> filas = new ArrayList<>();

    private final JTextField txtBuscar = new JTextField(20);
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnTodos = new JButton("Mostrar todos");
    private final JButton btnActivar = new JButton("Activar");
    private final JButton btnDesactivar = new JButton("Desactivar");
    private final JLabel lblConteo = new JLabel(" ");

    private final DefaultTableModel modelo =
            new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PnlGestionUsuarios(Usuario administrador,
            IUsuarioAdminRepositorio repositorio) {

        super(new BorderLayout(0, 8));
        this.administrador = administrador;
        this.repositorio = repositorio;
        construir();
        cargar();
    }

    private void construir() {
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Nombre o correo:"));
        norte.add(txtBuscar);
        norte.add(btnBuscar);
        norte.add(btnTodos);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setAutoCreateRowSorter(true);
        tabla.setDefaultRenderer(Object.class, new RenderizadorEstado());
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(190);

        JPanel sur = new JPanel(new BorderLayout());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnActivar);
        botones.add(btnDesactivar);
        sur.add(lblConteo, BorderLayout.WEST);
        sur.add(botones, BorderLayout.EAST);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> cargar());
        txtBuscar.addActionListener(e -> cargar());
        btnTodos.addActionListener(e -> {
            txtBuscar.setText("");
            cargar();
        });
        btnActivar.addActionListener(e -> cambiarEstado(true));
        btnDesactivar.addActionListener(e -> cambiarEstado(false));
    }

    /** Vuelve a consultar la lista con el filtro actual. */
    public void cargar() {
        try {
            List<UsuarioResumen> lista = repositorio.listar(
                    administrador.getId(), txtBuscar.getText()
            );

            filas.clear();
            filas.addAll(lista);
            modelo.setRowCount(0);

            for (UsuarioResumen u : lista) {
                modelo.addRow(new Object[]{
                    u.getId(),
                    u.getNombre(),
                    u.getCorreo(),
                    u.getTelefono(),
                    u.getMembresia(),
                    u.getRol(),
                    u.isActivo() ? "Activo" : "Inactivo"
                });
            }

            lblConteo.setText(lista.size() + " usuario(s)");

        } catch (ValidacionException e) {
            mostrar(e.getMessage(), "Sin permisos",
                    JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            mostrar(e.getMessage(), "Operación no realizada",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cambiarEstado(boolean activar) {
        int vista = tabla.getSelectedRow();

        if (vista < 0) {
            mostrar("Seleccione un usuario de la lista.", "Usuarios",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // La tabla puede estar ordenada: se convierte al indice del modelo.
        UsuarioResumen u = filas.get(tabla.convertRowIndexToModel(vista));

        int r = JOptionPane.showConfirmDialog(
                this,
                (activar ? "¿Activar" : "¿Desactivar") + " la cuenta de "
                        + u.getNombre() + " (" + u.getCorreo() + ")?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION
        );

        if (r != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            repositorio.cambiarEstado(
                    administrador.getId(), u.getId(), activar
            );
            cargar();

        } catch (ValidacionException e) {
            mostrar(e.getMessage(), "No permitido",
                    JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            mostrar(e.getMessage(), "Operación no realizada",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrar(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    /** Pinta en gris las filas de cuentas inactivas. */
    private class RenderizadorEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foco, int fila, int col) {

            Component c = super.getTableCellRendererComponent(
                    t, v, sel, foco, fila, col
            );

            if (!sel) {
                Object estado = t.getValueAt(fila, 6);
                c.setForeground("Inactivo".equals(estado)
                        ? Color.GRAY : t.getForeground());
            }
            return c;
        }
    }
}
