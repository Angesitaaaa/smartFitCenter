package cr.ac.ufidelitas.sc303.sem6.formularios;

import cr.ac.ufidelitas.sc303.sem6.clases.ExportadorCsv;
import cr.ac.ufidelitas.sc303.sem6.dao.MembresiaMySqlDAO;
import cr.ac.ufidelitas.sc303.sem6.entidades.Membresia;
import cr.ac.ufidelitas.sc303.sem6.entidades.Rol;
import cr.ac.ufidelitas.sc303.sem6.entidades.Socio;
import cr.ac.ufidelitas.sc303.sem6.entidades.Usuario;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IMembresiaRepositorio;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

// ventana del crud de membresias
// la ventana no tiene sql: todo lo pide al repositorio
// las consultas corren en un swingworker para que no se congele
public class FrmMembresias extends JFrame {

    private static final String[] COLUMNAS = {
        "Código", "Socio", "Cédula", "Tipo", "Inicio",
        "Fin", "Precio", "Pagos", "Estado"
    };

    private final IMembresiaRepositorio repositorio;
    private final Usuario usuarioActual;

    // la tabla no se edita directo, se edita con el formulario
    private final DefaultTableModel modelo =
            new DefaultTableModel(COLUMNAS, 0) {
                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modelo);

    // aqui se guardan los objetos de cada fila para no sacar el id de la tabla
    private List<Membresia> membresiasEnTabla = new ArrayList<>();

    // la que se esta editando, null si es nueva
    private Membresia seleccionada;

    // para que el combo de tipo no cambie la fecha fin mientras se carga una fila
    private boolean cargandoFormulario;

    // cuantas tareas de fondo estan corriendo (al abrir corren dos a la vez)
    private int tareasEnCurso;

    private final JTextField txtBuscar = new JTextField(22);
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnRefrescar = new JButton("Refrescar");

    private final JTextField txtCodigo = new JTextField(12);
    private final JComboBox<Socio> cboSocio = new JComboBox<>();
    private final JComboBox<String> cboTipo =
            new JComboBox<>(MembresiaMySqlDAO.TIPOS);
    private final JTextField txtInicio = new JTextField(12);
    private final JTextField txtFin = new JTextField(12);
    private final JTextField txtPrecio = new JTextField(12);
    private final JCheckBox chkActivo = new JCheckBox("Activa", true);

    private final JButton btnNuevo = new JButton("Nuevo");
    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnEliminar = new JButton("Eliminar");
    private final JButton btnExportar = new JButton("Exportar a CSV");
    private final JButton btnCerrar = new JButton("Cerrar");

    private final JLabel lblEstado = new JLabel(" ");

    public FrmMembresias(IMembresiaRepositorio repositorio, Usuario usuarioActual) {
        super("Gimnasio - Membresías");
        this.repositorio = repositorio;
        this.usuarioActual = usuarioActual;
        construir();
        cargarSocios();
        refrescarTabla();
    }

    private void construir() {
        // ---- arriba: busqueda
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Buscar (código, socio o cédula):"));
        norte.add(txtBuscar);
        norte.add(btnBuscar);
        norte.add(btnRefrescar);

        // ---- centro: la tabla
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        // anchos de las columnas para que se lean bien
        int[] anchos = {75, 180, 100, 85, 90, 90, 85, 50, 70};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Membresías registradas"));

        // ---- derecha: formulario
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Datos de la membresía"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        agregarFila(formulario, g, 0, "Código:", txtCodigo);
        agregarFila(formulario, g, 1, "Socio:", cboSocio);
        agregarFila(formulario, g, 2, "Tipo:", cboTipo);
        agregarFila(formulario, g, 3, "Fecha inicio (aaaa-mm-dd):", txtInicio);
        agregarFila(formulario, g, 4, "Fecha fin (aaaa-mm-dd):", txtFin);
        agregarFila(formulario, g, 5, "Precio (₡):", txtPrecio);
        agregarFila(formulario, g, 6, "Estado:", chkActivo);

        JPanel botonesForm = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botonesForm.add(btnNuevo);
        botonesForm.add(btnGuardar);
        botonesForm.add(btnEliminar);
        g.gridx = 0;
        g.gridy = 7;
        g.gridwidth = 2;
        formulario.add(botonesForm, g);

        g.gridy = 8;
        formulario.add(new JLabel(
                "<html><small>Seleccione una fila para modificarla.<br>"
                + "Una membresía con pagos no se puede eliminar.</small></html>"), g);

        JPanel este = new JPanel(new BorderLayout());
        este.add(formulario, BorderLayout.NORTH);

        // ---- abajo: estado y botones generales
        JPanel sur = new JPanel(new BorderLayout());
        lblEstado.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        sur.add(lblEstado, BorderLayout.WEST);
        JPanel botonesSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botonesSur.add(btnExportar);
        botonesSur.add(btnCerrar);
        sur.add(botonesSur, BorderLayout.EAST);

        add(norte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(este, BorderLayout.EAST);
        add(sur, BorderLayout.SOUTH);

        // ---- eventos
        btnBuscar.addActionListener(e -> refrescarTabla());
        txtBuscar.addActionListener(e -> refrescarTabla());
        btnRefrescar.addActionListener(e -> {
            txtBuscar.setText("");
            cargarSocios();
            refrescarTabla();
        });
        btnNuevo.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        btnExportar.addActionListener(e -> exportarCsv());
        btnCerrar.addActionListener(e -> dispose());
        cboTipo.addActionListener(e -> calcularFechaFin());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });

        // solo el administrador puede borrar, los demas pueden dar de baja
        if (!esAdministrador()) {
            btnEliminar.setToolTipText("Solo el Administrador puede eliminar.");
        }

        limpiarFormulario();
        habilitarBotones(true);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1380, 560);
        setLocationRelativeTo(null);
    }

    private void agregarFila(JPanel panel, GridBagConstraints g, int fila,
            String etiqueta, JComponent control) {
        g.gridwidth = 1;
        g.gridx = 0;
        g.gridy = fila;
        panel.add(new JLabel(etiqueta), g);
        g.gridx = 1;
        panel.add(control, g);
    }

    // unificacion: se usa la clase Rol del modulo de administracion
    private boolean esAdministrador() {
        return usuarioActual != null && usuarioActual.esAdministrador();
    }

    // el invitado solo puede consultar y exportar
    private boolean puedeEditar() {
        return usuarioActual != null && !Rol.esInvitado(usuarioActual.getRol());
    }

    // ------------------------------------------------------------ consultas

    private void cargarSocios() {
        enSegundoPlano(repositorio::listarSocios, socios -> {
            Socio antes = (Socio) cboSocio.getSelectedItem();
            cboSocio.removeAllItems();
            for (Socio s : socios) {
                cboSocio.addItem(s);
            }
            if (antes != null) {
                seleccionarSocio(antes.getId());
            } else {
                cboSocio.setSelectedIndex(-1);
            }
        });
    }

    private void refrescarTabla() {
        String texto = txtBuscar.getText();
        enSegundoPlano(() -> repositorio.buscar(texto), this::mostrarEnTabla);
    }

    private void mostrarEnTabla(List<Membresia> lista) {
        membresiasEnTabla = new ArrayList<>(lista);
        modelo.setRowCount(0);

        for (Membresia m : lista) {
            modelo.addRow(new Object[]{
                m.getCodigo(),
                m.getNombreSocio(),
                m.getCedulaSocio(),
                m.getTipo(),
                m.getFechaInicio(),
                m.getFechaFin(),
                m.getPrecio().toPlainString(),
                m.getCantidadPagos(),
                m.isActivo() ? "Activa" : "Inactiva"
            });
        }

        lblEstado.setText(lista.size() + " membresía(s) encontradas.");
    }

    // pasa los datos de la fila elegida al formulario
    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= membresiasEnTabla.size()) {
            return;
        }

        seleccionada = membresiasEnTabla.get(fila);

        cargandoFormulario = true;
        txtCodigo.setText(seleccionada.getCodigo());
        seleccionarSocio(seleccionada.getIdSocio());
        cboTipo.setSelectedItem(seleccionada.getTipo());
        txtInicio.setText(seleccionada.getFechaInicio().toString());
        txtFin.setText(seleccionada.getFechaFin().toString());
        txtPrecio.setText(seleccionada.getPrecio().toPlainString());
        chkActivo.setSelected(seleccionada.isActivo());
        cargandoFormulario = false;

        btnGuardar.setText("Guardar cambios");
    }

    // busca en el combo el socio por id (no por nombre)
    private void seleccionarSocio(int idSocio) {
        for (int i = 0; i < cboSocio.getItemCount(); i++) {
            if (cboSocio.getItemAt(i).getId() == idSocio) {
                cboSocio.setSelectedIndex(i);
                return;
            }
        }
        cboSocio.setSelectedIndex(-1);
    }

    // al escoger el tipo se sugiere la fecha fin segun la duracion
    private void calcularFechaFin() {
        if (cargandoFormulario) {
            return;
        }
        try {
            LocalDate inicio = LocalDate.parse(txtInicio.getText().trim());
            String tipo = (String) cboTipo.getSelectedItem();
            int meses;
            if ("Trimestral".equals(tipo)) {
                meses = 3;
            } else if ("Semestral".equals(tipo)) {
                meses = 6;
            } else if ("Anual".equals(tipo)) {
                meses = 12;
            } else {
                meses = 1;
            }
            txtFin.setText(inicio.plusMonths(meses).toString());
        } catch (DateTimeParseException e) {
            // si la fecha de inicio esta mal no se calcula nada
        }
    }

    // ------------------------------------------------------------ crud

    private void guardar() {
        if (!puedeEditar()) {
            advertencia("El rol Invitado solo puede consultar membresías.");
            return;
        }

        Membresia m;
        try {
            m = leerFormulario();
        } catch (ValidacionException e) {
            advertencia(e.getMessage());
            return;
        }

        boolean esNueva = m.getId() == 0;

        enSegundoPlano(() -> {
            if (esNueva) {
                repositorio.insertar(m);
            } else {
                repositorio.actualizar(m);
            }
            return m;
        }, guardada -> {
            JOptionPane.showMessageDialog(this,
                    esNueva
                            ? "Membresía " + guardada.getCodigo() + " registrada."
                            : "Membresía " + guardada.getCodigo() + " modificada.",
                    "Membresías", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            refrescarTabla();
        });
    }

    private void eliminar() {
        if (!esAdministrador()) {
            advertencia("Solo el Administrador puede eliminar membresías.");
            return;
        }

        if (seleccionada == null) {
            advertencia("Seleccione en la tabla la membresía que desea eliminar.");
            return;
        }

        Membresia m = seleccionada;

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar la membresía " + m.getCodigo()
                        + " de " + m.getNombreSocio() + "?\n"
                        + "Esta acción no se puede deshacer.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        enSegundoPlano(() -> {
            repositorio.eliminar(m.getId());
            return m;
        }, borrada -> {
            JOptionPane.showMessageDialog(this,
                    "Membresía " + borrada.getCodigo() + " eliminada.",
                    "Membresías", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            refrescarTabla();
        });
    }

    // convierte lo que se escribio en un objeto, los formatos se revisan aqui
    // y las reglas (precio > 0, fechas, repetidos) las revisa el dao
    private Membresia leerFormulario() throws ValidacionException {
        Membresia m = new Membresia();

        if (seleccionada != null) {
            m.setId(seleccionada.getId());
            m.setVersion(seleccionada.getVersion());
        }

        m.setCodigo(txtCodigo.getText().trim().toUpperCase());

        Socio socio = (Socio) cboSocio.getSelectedItem();
        if (socio == null) {
            throw new ValidacionException("Seleccione el socio.");
        }
        m.setIdSocio(socio.getId());
        m.setNombreSocio(socio.getNombre());

        m.setTipo((String) cboTipo.getSelectedItem());
        m.setFechaInicio(leerFecha(txtInicio, "inicio"));
        m.setFechaFin(leerFecha(txtFin, "fin"));

        String precio = txtPrecio.getText().trim();
        if (precio.isEmpty()) {
            throw new ValidacionException("Digite el precio.");
        }
        try {
            m.setPrecio(new BigDecimal(precio));
        } catch (NumberFormatException e) {
            throw new ValidacionException(
                    "El precio debe ser un número, por ejemplo 25000 o 25000.50");
        }

        m.setActivo(chkActivo.isSelected());
        return m;
    }

    private LocalDate leerFecha(JTextField campo, String nombre)
            throws ValidacionException {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            throw new ValidacionException("Digite la fecha de " + nombre + ".");
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new ValidacionException("La fecha de " + nombre
                    + " no es válida. Use el formato aaaa-mm-dd, por ejemplo 2026-12-01.");
        }
    }

    private void limpiarFormulario() {
        seleccionada = null;
        tabla.clearSelection();

        cargandoFormulario = true;
        txtCodigo.setText("");
        cboSocio.setSelectedIndex(-1);
        cboTipo.setSelectedIndex(0);
        txtInicio.setText(LocalDate.now().toString());
        txtPrecio.setText("");
        chkActivo.setSelected(true);
        cargandoFormulario = false;
        calcularFechaFin();

        btnGuardar.setText("Guardar");
        txtCodigo.requestFocusInWindow();
    }

    // ------------------------------------------------------------ csv

    private void exportarCsv() {
        if (modelo.getRowCount() == 0) {
            advertencia("No hay datos en la tabla para exportar.");
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar membresías como CSV");
        fc.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        fc.setSelectedFile(new File("membresias.csv"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File elegido = fc.getSelectedFile();
        // si no le pusieron la extension se la agregamos
        if (!elegido.getName().toLowerCase().endsWith(".csv")) {
            elegido = new File(elegido.getParentFile(), elegido.getName() + ".csv");
        }

        if (elegido.exists()) {
            int r = JOptionPane.showConfirmDialog(this,
                    "El archivo " + elegido.getName() + " ya existe. ¿Desea reemplazarlo?",
                    "Exportar a CSV", JOptionPane.YES_NO_OPTION);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
        }

        File archivo = elegido;

        // copia de la tabla hecha en el edt, asi el hilo de fondo no toca el jtable
        DefaultTableModel copia = new DefaultTableModel(COLUMNAS, 0);
        for (int f = 0; f < modelo.getRowCount(); f++) {
            Object[] fila = new Object[modelo.getColumnCount()];
            for (int c = 0; c < fila.length; c++) {
                fila[c] = modelo.getValueAt(f, c);
            }
            copia.addRow(fila);
        }

        enSegundoPlano(() -> ExportadorCsv.exportar(copia, archivo), filas ->
                JOptionPane.showMessageDialog(this,
                        "Se exportaron " + filas + " fila(s) a:\n" + archivo.getAbsolutePath(),
                        "Exportar a CSV", JOptionPane.INFORMATION_MESSAGE));
    }

    // ------------------------------------------------------------ hilos

    // corre la tarea fuera del edt y muestra el resultado de vuelta en el edt
    // igual al enSegundoPlano de PnlBaseDatos visto en la semana 10
    private <T> void enSegundoPlano(Callable<T> tarea, Consumer<T> alTerminar) {
        tareasEnCurso++;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        lblEstado.setText("Procesando, espere un momento...");
        habilitarBotones(false);

        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tarea.call();
            }

            @Override
            protected void done() {
                tareasEnCurso--;
                if (tareasEnCurso == 0) {
                    setCursor(Cursor.getDefaultCursor());
                    habilitarBotones(true);
                    lblEstado.setText(" ");
                }
                try {
                    alTerminar.accept(get());

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();

                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    if (causa instanceof ValidacionException) {
                        advertencia(causa.getMessage());
                    } else if (causa instanceof PersistenciaException) {
                        error(causa.getMessage());
                    } else if (causa instanceof IOException) {
                        error("No se pudo escribir el archivo: " + causa.getMessage());
                    } else {
                        error("Ocurrió un error inesperado: " + causa);
                    }
                }
            }
        }.execute();
    }

    private void habilitarBotones(boolean activo) {
        btnBuscar.setEnabled(activo);
        btnRefrescar.setEnabled(activo);
        btnNuevo.setEnabled(activo && puedeEditar());
        btnGuardar.setEnabled(activo && puedeEditar());
        btnEliminar.setEnabled(activo && esAdministrador());
        btnExportar.setEnabled(activo);
    }

    private void advertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Datos inválidos",
                JOptionPane.WARNING_MESSAGE);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Operación no realizada",
                JOptionPane.ERROR_MESSAGE);
    }
}
