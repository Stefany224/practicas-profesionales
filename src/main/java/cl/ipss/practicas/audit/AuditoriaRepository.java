package cl.ipss.practicas.audit;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AuditoriaRepository extends MongoRepository<RegistroAuditoria, String> {

    List<RegistroAuditoria> findByPracticaIdOrderByFechaDesc(Long practicaId);

    List<RegistroAuditoria> findTop50ByOrderByFechaDesc();
}
