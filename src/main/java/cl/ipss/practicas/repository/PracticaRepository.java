package cl.ipss.practicas.repository;

import cl.ipss.practicas.entity.Practica;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PracticaRepository extends JpaRepository<Practica, Long> {

    @EntityGraph(attributePaths = {"estudiante", "empresa", "jefeDirecto", "profesor"})
    List<Practica> findByEstudianteIdOrderByFechaInicioDesc(Long estudianteId);

    // Si un parametro viene vacio ese filtro no se aplica
    @EntityGraph(attributePaths = {"estudiante", "empresa", "jefeDirecto", "profesor"})
    @Query("""
            select p from Practica p
            where (:profesorId is null or p.profesor.id = :profesorId)
              and (:texto is null
                   or lower(concat(p.estudiante.nombres, ' ', p.estudiante.apellidos)) like :texto
                   or lower(p.estudiante.rut) like :texto
                   or lower(p.empresa.nombre) like :texto)
            order by p.fechaInicio desc
            """)
    List<Practica> buscar(@Param("profesorId") Long profesorId, @Param("texto") String texto);

    @EntityGraph(attributePaths = {"estudiante", "empresa", "jefeDirecto", "profesor"})
    Optional<Practica> findWithRelacionesById(Long id);
}
