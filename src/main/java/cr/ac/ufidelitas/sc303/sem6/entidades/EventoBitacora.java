package cr.ac.ufidelitas.sc303.sem6.entidades;

/** Tipos de evento que se guardan en la bitacora de accesos. */
public final class EventoBitacora {

    public static final String LOGIN_OK = "LOGIN_OK";
    public static final String LOGIN_FALLIDO = "LOGIN_FALLIDO";
    public static final String LOGOUT = "LOGOUT";
    public static final String CAMBIO_ESTADO = "CAMBIO_ESTADO";

    public static final String[] TODOS = {
        LOGIN_OK, LOGIN_FALLIDO, LOGOUT, CAMBIO_ESTADO
    };

    private EventoBitacora() {
    }
}
