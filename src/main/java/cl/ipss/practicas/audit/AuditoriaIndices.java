package cl.ipss.practicas.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.data.mongodb.core.index.MongoPersistentEntityIndexResolver;
import org.springframework.stereotype.Component;

// AuditoriaIndices crea en MongoDB los indices marcados con Indexed cuando la app termina de iniciar,
// si Atlas no responde solo queda el aviso en el log y el resto del sistema funciona igual
@Component
public class AuditoriaIndices {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaIndices.class);

    private final MongoTemplate mongoTemplate;

    public AuditoriaIndices(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void crearIndices() {
        try {
            IndexOperations indices = mongoTemplate.indexOps(RegistroAuditoria.class);
            new MongoPersistentEntityIndexResolver(mongoTemplate.getConverter().getMappingContext())
                    .resolveIndexFor(RegistroAuditoria.class)
                    .forEach(indices::createIndex);
            log.info("Indices de auditoria listos en MongoDB");
        } catch (RuntimeException ex) {
            log.warn("No se pudo conectar a MongoDB para crear los indices, el historial no estara disponible hasta que responda");
        }
    }
}
