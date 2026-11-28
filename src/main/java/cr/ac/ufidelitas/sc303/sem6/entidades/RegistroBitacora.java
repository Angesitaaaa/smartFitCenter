package cr.ac.ufidelitas.sc303.sem6.entidades;

import java.time.LocalDateTime;

/** Una fila de la bitacora de accesos. */
public class RegistroBitacora {

    private final long id;
    private final Integer usuarioId;
    private final String correo;
    private final String evento;
    private final String detalle;
    private final LocalDateTime fechaHora;

    public RegistroBitacora(long id, Integer usuarioId, String correo,
            String evento, String detalle, LocalDateTime fechaHora) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.correo = correo;
        this.evento = evento;
        this.detalle = detalle;
        this.fechaHora = fechaHora;
    }

    public long getId() { return id; }
    public Integer getUsuarioId() { return usuarioId; }
    public String getCorreo() { return correo; }
    public String getEvento() { return evento; }
    public String getDetalle() { return detalle; }
    public LocalDateTime getFechaHora() { return fechaHora; }
}
