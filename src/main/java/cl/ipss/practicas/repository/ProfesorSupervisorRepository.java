package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.ProfesorSupervisor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfesorSupervisorRepository extends JpaRepository<ProfesorSupervisor, Long> {

    Optional<ProfesorSupervisor> findByUsername(String username);

    List<ProfesorSupervisor> findAllByOrderByNombreCompletoAsc();
}
