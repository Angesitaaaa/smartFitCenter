package cr.ac.ufidelitas.sc303.sem6.puertos;

import cr.ac.ufidelitas.sc303.sem6.entidades.RegistroBitacora;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;

import java.util.List;

public interface IBitacoraRepositorio {

    /** Guarda un evento. usuarioId puede ser null (correo inexistente). */
    void registrar(Integer usuarioId, String correo, String evento,
            String detalle) throws PersistenciaException;

    /**
     * Consulta la bitacora (mas reciente primero). Solo un administrador
     * activo puede consultarla.
     *
     * @param filtroCorreo texto contenido en el correo; null o vacio = todos
     * @param evento       tipo de evento; null o vacio = todos
     * @param limite       maximo de filas a devolver
     */
    List<RegistroBitacora> consultar(int idSolicitante, String filtroCorreo,
            String evento, int limite)
            throws PersistenciaException, ValidacionException;
}
