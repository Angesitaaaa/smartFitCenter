package cr.ac.ufidelitas.sc303.sem6.puertos;

import cr.ac.ufidelitas.sc303.sem6.entidades.Usuario;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;

public interface IAutenticacionRepositorio {

    /**
     * Valida las credenciales contra la base de datos.
     *
     * @return el usuario autenticado, o null si el correo o la
     *         contrasena no coinciden (o la cuenta esta inactiva)
     * @throws ValidacionException si los datos digitados no son validos
     * @throws PersistenciaException si falla el acceso a MySQL
     */
    Usuario autenticar(String correo, String clave)
            throws PersistenciaException, ValidacionException;
}
