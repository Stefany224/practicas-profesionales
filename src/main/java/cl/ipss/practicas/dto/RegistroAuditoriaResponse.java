package cl.ipss.practicas.dto;

import cl.ipss.practicas.audit.CambioCampo;
import cl.ipss.practicas.enums.AccionAuditoria;

import java.time.LocalDateTime;
import java.util.List;

public record RegistroAuditoriaResponse(Long practicaId,
                                        AccionAuditoria accion,
                                        String usuario,
                                        String rol,
                                        LocalDateTime fecha,
                                        String resumen,
                                        List<CambioCampo> cambios) {
}
