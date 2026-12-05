package cl.ipss.practicas.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Payload de entrada para crear o actualizar jefes directos asociados a una empresa.
 */
@Getter
@Setter
public class JefeDirectoRequest {

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres.")
    private String nombreCompleto;

    @NotBlank(message = "El cargo es obligatorio.")
    @Size(max = 80, message = "El cargo no puede superar los 80 caracteres.")
    private String cargo;

    @NotBlank(message = "El teléfono es obligatorio.")
    @Size(max = 25, message = "El teléfono no puede superar los 25 caracteres.")
    private String telefono;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "Debe ingresar un correo válido.")
    @Size(max = 120, message = "El correo no puede superar los 120 caracteres.")
    private String email;

    @NotNull(message = "Debe seleccionar la empresa a la que pertenece el jefe directo.")
    private Long empresaId;
}
