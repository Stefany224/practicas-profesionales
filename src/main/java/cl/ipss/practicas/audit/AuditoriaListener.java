package cl.ipss.practicas.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
public class AuditoriaListener {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaListener.class);

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaListener(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    // AFTER_COMMIT hace que solo se registre lo que de verdad quedo guardado en PostgreSQL,
    // si la transaccion falla y se deshace no queda un registro falso en el historial
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void registrar(PracticaAuditadaEvent evento) {
        try {
            auditoriaRepository.save(new RegistroAuditoria(evento.practicaId(), evento.accion(), evento.usuario(),
                    evento.rol(), LocalDateTime.now(), evento.resumen(), cambios(evento.antes(), evento.despues())));
            log.info("Auditoria registrada, {} de la practica {} por {}", evento.accion(), evento.practicaId(), evento.usuario());
        } catch (RuntimeException ex) {
            // si MongoDB no responde la practica igual queda guardada, el error queda en el log para revisarlo
            log.error("No se pudo guardar la auditoria de la practica {} en MongoDB", evento.practicaId(), ex);
        }
    }

    static List<CambioCampo> cambios(Map<String, String> antes, Map<String, String> despues) {
        Set<String> campos = new LinkedHashSet<>(antes.keySet());
        campos.addAll(despues.keySet());
        List<CambioCampo> lista = new ArrayList<>();
        for (String campo : campos) {
            String valorAntes = antes.get(campo);
            String valorDespues = despues.get(campo);
            if (!Objects.equals(valorAntes, valorDespues)) {
                lista.add(new CambioCampo(campo, valorAntes, valorDespues));
            }
        }
        return lista;
    }
}
