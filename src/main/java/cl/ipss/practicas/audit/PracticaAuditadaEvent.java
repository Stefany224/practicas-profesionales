package cl.ipss.practicas.audit;

import cl.ipss.practicas.enums.AccionAuditoria;

import java.util.Map;

public record PracticaAuditadaEvent(Long practicaId,
                                    AccionAuditoria accion,
                                    String usuario,
                                    String rol,
                                    String resumen,
                                    Map<String, String> antes,
                                    Map<String, String> despues) {
}
