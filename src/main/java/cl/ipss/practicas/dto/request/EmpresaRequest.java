package cl.ipss.practicas.dto.request;

import cl.ipss.practicas.validation.RutChileno;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Payload de entrada para crear o actualizar empresas receptoras.
 */
@Getter
@Setter
public class EmpresaRequest {

    @NotBlank(message = "El RUT de la empresa es obligatorio.")
    @RutChileno
    private String rutEmpresa;

    @NotBlank(message = "El nombre de la empresa es obligatorio.")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres.")
    private String nombre;

    @NotBlank(message = "El rubro es obligatorio.")
    @Size(max = 80, message = "El rubro no puede superar los 80 caracteres.")
    private String rubro;

    @NotBlank(message = "La dirección es obligatoria.")
    @Size(max = 180, message = "La dirección no puede superar los 180 caracteres.")
    private String direccion;

    @NotBlank(message = "El teléfono es obligatorio.")
    @Size(max = 25, message = "El teléfono no puede superar los 25 caracteres.")
    private String telefono;

    @NotBlank(message = "El correo de contacto es obligatorio.")
    @Email(message = "Debe ingresar un correo de contacto válido.")
    @Size(max = 120, message = "El correo no puede superar los 120 caracteres.")
    private String emailContacto;
}
