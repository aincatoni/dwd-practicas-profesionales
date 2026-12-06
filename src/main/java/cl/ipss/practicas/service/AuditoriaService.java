package cl.ipss.practicas.service;

import cl.ipss.practicas.dto.response.AuditoriaResponse;
import cl.ipss.practicas.exception.AccesoDenegadoNegocioException;
import cl.ipss.practicas.model.AccionAuditoria;
import cl.ipss.practicas.repository.AuditoriaEventoRepository;
import cl.ipss.practicas.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditoriaService {

    private static final Pattern PATRON_ENTIDAD_NUMERAL = Pattern.compile("^(.+?)\\s*#\\s*(\\d+)$");
    private static final Pattern PATRON_SOLO_ID = Pattern.compile("^#?\\s*(\\d+)$");
    private static final Pattern PATRON_ENTIDAD_ESPACIO_ID = Pattern.compile("^([A-Za-zÁÉÍÓÚáéíóúÑñ]+)\\s+(\\d+)$");

    private final AuditoriaEventoRepository auditoriaRepository;

    public List<AuditoriaResponse> listar(String entidad, AccionAuditoria accion, UsuarioActual actor) {
        if (!actor.esProfesor()) {
            throw new AccesoDenegadoNegocioException("Solo los profesores supervisores pueden consultar la auditoría.");
        }

        String entidadTexto = null;
        Long entidadId = null;

        if (entidad != null && !entidad.isBlank()) {
            String texto = entidad.trim();
            try {
                Matcher matcherNumeral = PATRON_ENTIDAD_NUMERAL.matcher(texto);
                Matcher matcherSoloId = PATRON_SOLO_ID.matcher(texto);
                Matcher matcherEspacio = PATRON_ENTIDAD_ESPACIO_ID.matcher(texto);

                if (matcherNumeral.matches()) {
                    String nombre = matcherNumeral.group(1).trim();
                    entidadTexto = nombre.isEmpty() ? null : nombre;
                    entidadId = Long.parseLong(matcherNumeral.group(2));
                } else if (matcherSoloId.matches()) {
                    entidadId = Long.parseLong(matcherSoloId.group(1));
                } else if (matcherEspacio.matches()) {
                    entidadTexto = matcherEspacio.group(1).trim();
                    entidadId = Long.parseLong(matcherEspacio.group(2));
                } else {
                    entidadTexto = texto;
                }
            } catch (NumberFormatException ex) {
                return List.of();
            }
        }

        return auditoriaRepository.buscarConFiltros(entidadTexto, entidadId, accion).stream()
                .map(AuditoriaResponse::fromEntity)
                .toList();
    }
}
