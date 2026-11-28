package cr.ac.ufidelitas.sc303.sem6.dao;

import cr.ac.ufidelitas.sc303.sem6.clases.Conexion;
import cr.ac.ufidelitas.sc303.sem6.entidades.Membresia;
import cr.ac.ufidelitas.sc303.sem6.entidades.Socio;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;
import cr.ac.ufidelitas.sc303.sem6.puertos.IMembresiaRepositorio;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// dao de membresias: aqui va todo el sql, la ventana no toca la base
// cada metodo abre su propia conexion con try-with-resources
public class MembresiaMySqlDAO implements IMembresiaRepositorio {

    // tipos que acepta la tabla (tambien hay un check en mysql)
    public static final String[] TIPOS =
            {"Mensual", "Trimestral", "Semestral", "Anual"};

    // codigo tipo MEM-001
    private static final String PATRON_CODIGO = "^[A-Z]{3}-\\d{3}$";

    private static final BigDecimal PRECIO_MAXIMO =
            new BigDecimal("1000000");

    // codigos de error de mysql que se ven en clase
    private static final int ERROR_DUPLICADO = 1062;
    private static final int ERROR_TIENE_HIJOS = 1451;
    private static final int ERROR_PADRE_NO_EXISTE = 1452;

    // join con socio para traer el nombre y la cedula
    // y left join con pago para contar cuantos pagos tiene cada membresia
    private static final String SQL_BUSCAR =
            "SELECT m.id, m.codigo, m.id_socio, m.tipo, m.fecha_inicio, "
            + "m.fecha_fin, m.precio, m.activo, m.version, "
            + "s.nombre AS socio, s.cedula AS cedula_socio, "
            + "COUNT(p.id) AS pagos "
            + "FROM membresia m "
            + "JOIN socio s ON s.id = m.id_socio "
            + "LEFT JOIN pago p ON p.id_membresia = m.id "
            + "WHERE (m.codigo LIKE ? OR s.nombre LIKE ? OR s.cedula LIKE ?) "
            + "GROUP BY m.id, m.codigo, m.id_socio, m.tipo, m.fecha_inicio, "
            + "m.fecha_fin, m.precio, m.activo, m.version, s.nombre, s.cedula "
            + "ORDER BY m.codigo";

    private static final String SQL_SOCIOS =
            "SELECT id, cedula, nombre FROM socio "
            + "WHERE activo = TRUE ORDER BY nombre";

    private static final String SQL_EXISTE_CODIGO =
            "SELECT id FROM membresia WHERE codigo = ? AND id <> ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO membresia (codigo, id_socio, tipo, fecha_inicio, "
            + "fecha_fin, precio, activo) VALUES (?, ?, ?, ?, ?, ?, ?)";

    // la version evita que dos personas se pisen al editar lo mismo
    private static final String SQL_ACTUALIZAR =
            "UPDATE membresia SET codigo = ?, id_socio = ?, tipo = ?, "
            + "fecha_inicio = ?, fecha_fin = ?, precio = ?, activo = ?, "
            + "version = version + 1 "
            + "WHERE id = ? AND version = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM membresia WHERE id = ?";

    @Override
    public List<Socio> listarSocios() throws PersistenciaException {
        List<Socio> socios = new ArrayList<>();

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SOCIOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Socio s = new Socio();
                s.setId(rs.getInt("id"));
                s.setCedula(rs.getString("cedula"));
                s.setNombre(rs.getString("nombre"));
                socios.add(s);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo cargar la lista de socios.", e
            );
        }

        return socios;
    }

    @Override
    public List<Membresia> buscar(String texto) throws PersistenciaException {
        // el % va en el valor, nunca pegado dentro del sql
        String filtro = "%" + (texto == null ? "" : texto.trim()) + "%";
        List<Membresia> lista = new ArrayList<>();

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {

            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerFila(rs));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron consultar las membresias.", e
            );
        }

        return lista;
    }

    @Override
    public int insertar(Membresia m)
            throws PersistenciaException, ValidacionException {

        validar(m);
        validarCodigoRepetido(m);

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            llenarParametros(ps, m);
            ps.executeUpdate();

            // el id que asigno el auto_increment (nunca select max(id))
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    m.setId(llaves.getInt(1));
                }
            }

            return m.getId();

        } catch (SQLIntegrityConstraintViolationException e) {
            throw traducirRestriccion(e, m);

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo guardar la membresia.", e
            );
        }
    }

    @Override
    public void actualizar(Membresia m)
            throws PersistenciaException, ValidacionException {

        if (m.getId() <= 0) {
            throw new ValidacionException(
                    "Seleccione en la tabla la membresia que desea modificar."
            );
        }

        validar(m);
        validarCodigoRepetido(m);

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {

            llenarParametros(ps, m);
            ps.setInt(8, m.getId());
            ps.setInt(9, m.getVersion());

            // si no cambio ninguna fila es que otro la modifico o la borro
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "Otro usuario modifico o elimino la membresia "
                                + m.getCodigo()
                                + ". Refresque la tabla e intente de nuevo."
                );
            }

            m.setVersion(m.getVersion() + 1);

        } catch (SQLIntegrityConstraintViolationException e) {
            throw traducirRestriccion(e, m);

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo modificar la membresia.", e
            );
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "La membresia ya no existe. Refresque la tabla."
                );
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            // error 1451: la membresia tiene pagos que la usan (fk de pago)
            if (e.getErrorCode() == ERROR_TIENE_HIJOS) {
                throw new PersistenciaException(
                        "No se puede eliminar la membresia porque ya tiene "
                                + "pagos registrados.\n"
                                + "Si ya no se usa, desmarque \"Activa\" "
                                + "y guarde para darla de baja.",
                        e
                );
            }

            throw new PersistenciaException(
                    "No se pudo eliminar: la base de datos lo impide.", e
            );

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo eliminar la membresia.", e
            );
        }
    }

    // ---------------------------------------------------- metodos de apoyo

    private Membresia leerFila(ResultSet rs) throws SQLException {
        Membresia m = new Membresia();
        m.setId(rs.getInt("id"));
        m.setCodigo(rs.getString("codigo"));
        m.setIdSocio(rs.getInt("id_socio"));
        m.setTipo(rs.getString("tipo"));
        m.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        m.setFechaFin(rs.getDate("fecha_fin").toLocalDate());
        m.setPrecio(rs.getBigDecimal("precio"));
        m.setActivo(rs.getBoolean("activo"));
        m.setVersion(rs.getInt("version"));
        m.setNombreSocio(rs.getString("socio"));
        m.setCedulaSocio(rs.getString("cedula_socio"));
        m.setCantidadPagos(rs.getInt("pagos"));
        return m;
    }

    // los primeros 7 parametros son iguales en el insert y en el update
    private void llenarParametros(PreparedStatement ps, Membresia m)
            throws SQLException {

        ps.setString(1, m.getCodigo());
        ps.setInt(2, m.getIdSocio());
        ps.setString(3, m.getTipo());
        ps.setDate(4, Date.valueOf(m.getFechaInicio()));
        ps.setDate(5, Date.valueOf(m.getFechaFin()));
        ps.setBigDecimal(6, m.getPrecio());
        ps.setBoolean(7, m.isActivo());
    }

    // validaciones en java antes de ir a la base
    private void validar(Membresia m) throws ValidacionException {
        if (m == null) {
            throw new ValidacionException("No hay datos de la membresia.");
        }

        String codigo = m.getCodigo() == null
                ? "" : m.getCodigo().trim().toUpperCase();

        if (codigo.isEmpty()) {
            throw new ValidacionException("Digite el codigo de la membresia.");
        }

        if (!codigo.matches(PATRON_CODIGO)) {
            throw new ValidacionException(
                    "El codigo debe tener el formato AAA-000, "
                            + "por ejemplo MEM-013."
            );
        }

        m.setCodigo(codigo);

        if (m.getIdSocio() <= 0) {
            throw new ValidacionException("Seleccione el socio.");
        }

        if (m.getTipo() == null
                || !Arrays.asList(TIPOS).contains(m.getTipo())) {
            throw new ValidacionException("Seleccione un tipo de membresia valido.");
        }

        if (m.getFechaInicio() == null || m.getFechaFin() == null) {
            throw new ValidacionException(
                    "Digite las fechas con el formato aaaa-mm-dd."
            );
        }

        if (!m.getFechaFin().isAfter(m.getFechaInicio())) {
            throw new ValidacionException(
                    "La fecha de fin debe ser posterior a la fecha de inicio."
            );
        }

        if (m.getPrecio() == null
                || m.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacionException("El precio debe ser mayor que 0.");
        }

        if (m.getPrecio().compareTo(PRECIO_MAXIMO) > 0) {
            throw new ValidacionException(
                    "El precio no puede ser mayor que 1 000 000."
            );
        }

        if (m.getPrecio().scale() > 2) {
            throw new ValidacionException(
                    "El precio admite como maximo 2 decimales."
            );
        }
    }

    // revisa que el codigo no lo tenga otra membresia
    // igual la columna es unique, por si dos lo guardan al mismo tiempo
    private void validarCodigoRepetido(Membresia m)
            throws PersistenciaException, ValidacionException {

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE_CODIGO)) {

            ps.setString(1, m.getCodigo());
            ps.setInt(2, m.getId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new ValidacionException(
                            "Ya existe una membresia con el codigo "
                                    + m.getCodigo() + "."
                    );
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo verificar el codigo.", e
            );
        }
    }

    // cambia el error tecnico de mysql por un mensaje que se entienda
    private PersistenciaException traducirRestriccion(
            SQLIntegrityConstraintViolationException e, Membresia m) {

        switch (e.getErrorCode()) {
            case ERROR_DUPLICADO:
                return new PersistenciaException(
                        "Ya existe una membresia con el codigo "
                                + m.getCodigo() + ".", e
                );
            case ERROR_PADRE_NO_EXISTE:
                return new PersistenciaException(
                        "El socio seleccionado ya no existe. "
                                + "Refresque la lista de socios.", e
                );
            default:
                return new PersistenciaException(
                        "Los datos no cumplen una restriccion de la base.", e
                );
        }
    }
}
