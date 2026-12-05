package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.PracticaProfesional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PracticaProfesionalRepository extends JpaRepository<PracticaProfesional, Long> {

    @EntityGraph(attributePaths = {"estudiante", "profesorSupervisor", "empresa", "jefeDirecto"})
    @Query("SELECT p FROM PracticaProfesional p WHERE p.id = :id")
    Optional<PracticaProfesional> findByIdConRelaciones(@Param("id") Long id);

    @EntityGraph(attributePaths = {"estudiante", "profesorSupervisor", "empresa", "jefeDirecto"})
    List<PracticaProfesional> findByEstudianteIdOrderByIdDesc(Long estudianteId);

    @EntityGraph(attributePaths = {"estudiante", "profesorSupervisor", "empresa", "jefeDirecto"})
    @Query("""
            SELECT p FROM PracticaProfesional p
            WHERE (:estudianteId IS NULL OR p.estudiante.id = :estudianteId)
              AND (:empresaId IS NULL OR p.empresa.id = :empresaId)
              AND (:estado IS NULL OR p.estado = :estado)
            ORDER BY p.id DESC
            """)
    List<PracticaProfesional> buscarConFiltros(@Param("estudianteId") Long estudianteId,
                                               @Param("empresaId") Long empresaId,
                                               @Param("estado") EstadoPractica estado);

    boolean existsByEmpresaId(Long empresaId);

    boolean existsByJefeDirectoId(Long jefeDirectoId);

    boolean existsByEstudianteId(Long estudianteId);

    boolean existsByProfesorSupervisorId(Long profesorId);
}
