package cr.ac.ufidelitas.sc303.sem6.entidades;

/** Roles reconocidos por el sistema. */
public final class Rol {

    public static final String ADMINISTRADOR = "Administrador";
    public static final String USUARIO = "Usuario";

    private Rol() {
    }

    /** Cualquier rol distinto de Administrador (Usuario, Invitado) es regular. */
    public static boolean esAdministrador(String rol) {
        return ADMINISTRADOR.equalsIgnoreCase(rol == null ? "" : rol.trim());
    }
}
