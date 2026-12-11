package cl.ipss.practicas.repository;

import cl.ipss.practicas.entity.JefeDirecto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JefeDirectoRepository extends JpaRepository<JefeDirecto, Long> {

    Optional<JefeDirecto> findByEmpresaIdAndEmailIgnoreCase(Long empresaId, String email);
}
