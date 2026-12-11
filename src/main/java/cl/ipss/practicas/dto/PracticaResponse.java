package cl.ipss.practicas.dto;

import cl.ipss.practicas.enums.EstadoPractica;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PracticaResponse(
        Long id,
        Long estudianteId,
        String estudianteNombre,
        String estudianteRut,
        String estudianteCarrera,
        String estudianteEmail,
        String estudianteTelefono,
        String empresaNombre,
        String empresaRut,
        String empresaRubro,
        String empresaDireccion,
        String empresaTelefono,
        String empresaEmail,
        String jefeNombre,
        String jefeCargo,
        String jefeEmail,
        String jefeTelefono,
        Long profesorId,
        String profesorNombre,
        String profesorEmail,
        String profesorDepartamento,
        LocalDate fechaInicio,
        LocalDate fechaTermino,
        String descripcion,
        EstadoPractica estado,
        String creadoPor,
        LocalDateTime creadoEn,
        String modificadoPor,
        LocalDateTime modificadoEn) {
}
