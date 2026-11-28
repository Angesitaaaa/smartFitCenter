package cr.ac.ufidelitas.sc303.sem6.puertos;

import cr.ac.ufidelitas.sc303.sem6.entidades.Membresia;
import cr.ac.ufidelitas.sc303.sem6.entidades.Socio;
import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;

import java.util.List;

// contrato del crud de membresias, la ventana solo conoce esta interfaz
public interface IMembresiaRepositorio {

    // socios activos para llenar el combo de la llave foranea
    List<Socio> listarSocios() throws PersistenciaException;

    // lista con join, texto vacio trae todas
    List<Membresia> buscar(String texto) throws PersistenciaException;

    // devuelve el id que genero mysql
    int insertar(Membresia membresia)
            throws PersistenciaException, ValidacionException;

    void actualizar(Membresia membresia)
            throws PersistenciaException, ValidacionException;

    void eliminar(int id) throws PersistenciaException;
}
