package cl.ipss.practicas.service.impl;

import cl.ipss.practicas.audit.AuditoriaRepository;
import cl.ipss.practicas.audit.CambioCampo;
import cl.ipss.practicas.audit.RegistroAuditoria;
import cl.ipss.practicas.dto.RegistroAuditoriaResponse;
import cl.ipss.practicas.service.AuditoriaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@PreAuthorize("hasRole('PROFESOR')")
public class AuditoriaServiceImpl implements AuditoriaService {

    private static final Map<String, String> ETIQUETAS = Map.of(
            "estudiante", "Estudiante",
            "empresa", "Empresa",
            "jefeDirecto", "Jefe directo",
            "profesorSupervisor", "Profesor supervisor",
            "fechaInicio", "Fecha de inicio",
            "fechaTermino", "Fecha de término",
            "descripcion", "Descripción");

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaServiceImpl(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    @Override
    public List<RegistroAuditoriaResponse> historialDe(Long practicaId) {
        return auditoriaRepository.findByPracticaIdOrderByFechaDesc(practicaId).stream().map(this::aRespuesta).toList();
    }

    @Override
    public List<RegistroAuditoriaResponse> recientes() {
        return auditoriaRepository.findTop50ByOrderByFechaDesc().stream().map(this::aRespuesta).toList();
    }

    private RegistroAuditoriaResponse aRespuesta(RegistroAuditoria r) {
        List<CambioCampo> cambios = r.getCambios() == null ? List.of() : r.getCambios().stream()
                .map(c -> new CambioCampo(ETIQUETAS.getOrDefault(c.campo(), c.campo()), c.antes(), c.despues()))
                .toList();
        return new RegistroAuditoriaResponse(r.getPracticaId(), r.getAccion(), r.getUsuario(), r.getRol(),
                r.getFecha(), r.getResumen(), cambios);
    }
}
