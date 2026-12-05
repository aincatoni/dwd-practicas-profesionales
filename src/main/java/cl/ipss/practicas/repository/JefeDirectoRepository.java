package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.JefeDirecto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JefeDirectoRepository extends JpaRepository<JefeDirecto, Long> {

    @EntityGraph(attributePaths = "empresa")
    List<JefeDirecto> findAllByOrderByNombreCompletoAsc();

    @EntityGraph(attributePaths = "empresa")
    List<JefeDirecto> findByEmpresaIdOrderByNombreCompletoAsc(Long empresaId);

    @EntityGraph(attributePaths = "empresa")
    Optional<JefeDirecto> findWithEmpresaById(Long id);

    boolean existsByEmpresaId(Long empresaId);
}
