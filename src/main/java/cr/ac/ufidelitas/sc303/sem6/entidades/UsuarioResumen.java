package cr.ac.ufidelitas.sc303.sem6.entidades;

/** Fila del listado de administracion. Nunca incluye clave ni salt. */
public class UsuarioResumen {

    private final int id;
    private final String nombre;
    private final String correo;
    private final String telefono;
    private final String membresia;
    private final String rol;
    private final boolean activo;

    public UsuarioResumen(int id, String nombre, String correo,
            String telefono, String membresia, String rol, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.membresia = membresia;
        this.rol = rol;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getMembresia() { return membresia; }
    public String getRol() { return rol; }
    public boolean isActivo() { return activo; }
}
