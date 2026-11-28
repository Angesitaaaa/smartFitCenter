package cr.ac.ufidelitas.sc303.sem6.formularios;

import cr.ac.ufidelitas.sc303.sem6.entidades.EventoBitacora;
import cr.ac.ufidelitas.sc303.sem6.entidades.RegistroBitacora;
import cr.ac.ufidelitas.sc303.sem6.entidades.Usuario;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IBitacoraRepositorio;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Pestana de consulta del historial de accesos. */
public class PnlBitacora extends JPanel {

    private static final int LIMITE = 500;
    private static final String TODOS = "(Todos)";
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String[] COLUMNAS = {
        "Fecha y hora", "Correo", "Evento", "Detalle"
    };

    private final Usuario administrador;
    private final IBitacoraRepositorio repositorio;

    private final JTextField txtCorreo = new JTextField(18);
    private final JComboBox<String> cmbEvento = new JComboBox<>();
    private final JButton btnConsultar = new JButton("Consultar");
    private final JButton btnLimpiar = new JButton("Limpiar filtros");
    private final JLabel lblConteo = new JLabel(" ");

    private final DefaultTableModel modelo =
            new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PnlBitacora(Usuario administrador, IBitacoraRepositorio repositorio) {
        super(new BorderLayout(0, 8));
        this.administrador = administrador;
        this.repositorio = repositorio;
        construir();
        cargar();
    }

    private void construir() {
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        cmbEvento.addItem(TODOS);
        for (String ev : EventoBitacora.TODOS) {
            cmbEvento.addItem(ev);
        }

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Correo:"));
        norte.add(txtCorreo);
        norte.add(new JLabel("Evento:"));
        norte.add(cmbEvento);
        norte.add(btnConsultar);
        norte.add(btnLimpiar);

        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(190);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(220);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(lblConteo, BorderLayout.SOUTH);

        btnConsultar.addActionListener(e -> cargar());
        txtCorreo.addActionListener(e -> cargar());
        btnLimpiar.addActionListener(e -> {
            txtCorreo.setText("");
            cmbEvento.setSelectedIndex(0);
            cargar();
        });
    }

    /** Vuelve a consultar la bitacora con los filtros actuales. */
    public void cargar() {
        String evento = TODOS.equals(cmbEvento.getSelectedItem())
                ? null : (String) cmbEvento.getSelectedItem();

        try {
            List<RegistroBitacora> lista = repositorio.consultar(
                    administrador.getId(), txtCorreo.getText(), evento, LIMITE
            );

            modelo.setRowCount(0);

            for (RegistroBitacora r : lista) {
                modelo.addRow(new Object[]{
                    r.getFechaHora() == null
                            ? "" : r.getFechaHora().format(FORMATO),
                    r.getCorreo(),
                    r.getEvento(),
                    r.getDetalle()
                });
            }

            lblConteo.setText(lista.size() + " registro(s)"
                    + (lista.size() >= LIMITE
                            ? " (se muestran los " + LIMITE
                                    + " más recientes)" : ""));

        } catch (ValidacionException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Sin permisos", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Operación no realizada", JOptionPane.ERROR_MESSAGE);
        }
    }
}
