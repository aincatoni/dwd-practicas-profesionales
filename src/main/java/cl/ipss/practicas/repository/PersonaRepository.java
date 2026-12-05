package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonaRepository extends JpaRepository<Persona, Long> {

    Optional<Persona> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByRut(String rut);

    boolean existsByEmail(String email);
}
