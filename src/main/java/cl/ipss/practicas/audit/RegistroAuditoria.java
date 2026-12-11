package cl.ipss.practicas.audit;

import cl.ipss.practicas.enums.AccionAuditoria;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "auditoria_practicas")
public class RegistroAuditoria {

    @Id
    private String id;

    @Indexed
    private Long practicaId;

    private AccionAuditoria accion;
    private String usuario;
    private String rol;

    @Indexed
    private LocalDateTime fecha;

    private String resumen;

    private List<CambioCampo> cambios;

    public RegistroAuditoria() {
    }

    public RegistroAuditoria(Long practicaId, AccionAuditoria accion, String usuario, String rol,
                             LocalDateTime fecha, String resumen, List<CambioCampo> cambios) {
        this.practicaId = practicaId;
        this.accion = accion;
        this.usuario = usuario;
        this.rol = rol;
        this.fecha = fecha;
        this.resumen = resumen;
        this.cambios = cambios;
    }

    public String getId() { return id; }
    public Long getPracticaId() { return practicaId; }
    public AccionAuditoria getAccion() { return accion; }
    public String getUsuario() { return usuario; }
    public String getRol() { return rol; }
    public LocalDateTime getFecha() { return fecha; }
    public String getResumen() { return resumen; }
    public List<CambioCampo> getCambios() { return cambios; }
}
