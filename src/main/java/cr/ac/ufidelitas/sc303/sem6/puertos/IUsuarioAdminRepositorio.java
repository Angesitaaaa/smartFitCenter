package cr.ac.ufidelitas.sc303.sem6.puertos;

import cr.ac.ufidelitas.sc303.sem6.entidades.UsuarioResumen;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;

import java.util.List;

public interface IUsuarioAdminRepositorio {

    /** Lista usuarios por nombre o correo (null o vacio = todos). */
    List<UsuarioResumen> listar(int idSolicitante, String filtro)
            throws PersistenciaException, ValidacionException;

    /**
     * Activa o desactiva una cuenta y deja el hecho en la bitacora.
     *
     * @throws ValidacionException si el solicitante no es administrador,
     *         intenta desactivarse a si mismo o desactivar al ultimo
     *         administrador activo
     */
    void cambiarEstado(int idSolicitante, int idUsuario, boolean activo)
            throws PersistenciaException, ValidacionException;
}
