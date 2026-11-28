package cr.ac.ufidelitas.sc303.sem6.puertos;

import cr.ac.ufidelitas.sc303.sem6.excepciones.PersistenciaException;
import cr.ac.ufidelitas.sc303.sem6.excepciones.ValidacionException;

public interface IRecuperacionRepositorio {

    String obtenerPregunta(String correo)
            throws PersistenciaException, ValidacionException;

    void configurarPregunta(
            String correo,
            String claveActual,
            String pregunta,
            String respuesta)
            throws PersistenciaException, ValidacionException;

    void restablecerClave(
            String correo,
            String preguntaEsperada,
            String respuesta,
            String nuevaClave,
            String confirmacion)
            throws PersistenciaException, ValidacionException;
}