package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    boolean existsByRutEmpresa(String rutEmpresa);

    boolean existsByRutEmpresaAndIdNot(String rutEmpresa, Long id);

    List<Empresa> findAllByOrderByNombreAsc();
}
