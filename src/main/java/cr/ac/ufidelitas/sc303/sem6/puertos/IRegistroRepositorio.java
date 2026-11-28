package cr.ac.ufidelitas.sc303.sem6.puertos;

import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;

public interface IRegistroRepositorio {
    void registrarUsuario(
            String nombre, 
            String telefono, 
            String observaciones, 
            String correo, 
            String clave,
            String pregunta,
            String respuesta) 
            throws PersistenciaException, ValidacionException;
}
