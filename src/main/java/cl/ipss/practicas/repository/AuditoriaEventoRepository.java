package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.model.AuditoriaEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AuditoriaEventoRepository extends JpaRepository<AuditoriaEvento, Long> {

    @Query("""
            SELECT a FROM AuditoriaEvento a
            WHERE (:entidad IS NULL OR UPPER(a.entidad) = UPPER(:entidad))
              AND (:accion IS NULL OR a.accion = :accion)
            ORDER BY a.fechaHora DESC, a.id DESC
            """)
    List<AuditoriaEvento> buscarConFiltros(@Param("entidad") String entidad,
                                           @Param("accion") AccionAuditoria accion);
}
