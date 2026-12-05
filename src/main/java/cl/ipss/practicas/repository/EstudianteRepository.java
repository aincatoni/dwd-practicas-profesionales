package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByUsername(String username);

    List<Estudiante> findAllByOrderByNombreCompletoAsc();
}
