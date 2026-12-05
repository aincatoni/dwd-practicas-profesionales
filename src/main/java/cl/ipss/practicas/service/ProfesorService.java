package cl.ipss.practicas.service;

import cl.ipss.practicas.dto.response.ProfesorResponse;
import cl.ipss.practicas.repository.ProfesorSupervisorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfesorService {

    private final ProfesorSupervisorRepository profesorRepository;

    public List<ProfesorResponse> listar() {
        return profesorRepository.findAllByOrderByNombreCompletoAsc().stream()
                .map(ProfesorResponse::fromEntity)
                .toList();
    }
}
