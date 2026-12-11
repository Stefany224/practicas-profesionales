package cl.ipss.practicas.repository;

import cl.ipss.practicas.entity.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    List<Estudiante> findByActivoTrueOrderByApellidosAscNombresAsc();
}
