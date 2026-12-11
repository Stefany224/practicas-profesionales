package cl.ipss.practicas.repository;

import cl.ipss.practicas.enums.Carrera;
import cl.ipss.practicas.entity.Profesor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {

    List<Profesor> findByActivoTrueOrderByApellidosAscNombresAsc();

    List<Profesor> findByActivoTrueAndDepartamentoOrderByApellidosAscNombresAsc(Carrera departamento);
}
