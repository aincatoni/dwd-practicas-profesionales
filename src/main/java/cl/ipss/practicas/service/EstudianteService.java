package cl.ipss.practicas.service;

import cl.ipss.practicas.dto.response.EstudianteResponse;
import cl.ipss.practicas.exception.RecursoNoEncontradoException;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public List<EstudianteResponse> listarVisibles(UsuarioActual actor) {
        if (actor.esEstudiante()) {
            return estudianteRepository.findById(actor.id())
                    .map(EstudianteResponse::fromEntity)
                    .map(List::of)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Perfil de estudiante no encontrado."));
        }
        return estudianteRepository.findAllByOrderByNombreCompletoAsc().stream()
                .map(EstudianteResponse::fromEntity)
                .toList();
    }
}
