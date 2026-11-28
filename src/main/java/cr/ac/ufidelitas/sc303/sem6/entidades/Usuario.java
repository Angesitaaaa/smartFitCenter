package cr.ac.ufidelitas.sc303.sem6.entidades;

/**
 * Usuario autenticado. Solo guarda datos de sesion: nunca la clave,
 * el salt ni los datos de la pregunta de seguridad.
 */
public class Usuario {

    private final int id;
    private final String nombre;
    private final String correo;
    private final String telefono;
    private final String rol;

    public Usuario(
            int id,
            String nombre,
            String correo,
            String telefono,
            String rol) {

        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.rol = rol;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getRol() {
        return rol;
    }

    public boolean esAdministrador() {
        return Rol.esAdministrador(rol);
    }
}
