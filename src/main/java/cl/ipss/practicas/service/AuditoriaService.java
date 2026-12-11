package cl.ipss.practicas.service;

import cl.ipss.practicas.dto.RegistroAuditoriaResponse;

import java.util.List;

public interface AuditoriaService {

    List<RegistroAuditoriaResponse> historialDe(Long practicaId);

    List<RegistroAuditoriaResponse> recientes();
}
