package cl.maderasfinas.compras.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProveedorRequest(
    @NotBlank @Size(max = 20) String rut,
    @NotBlank @Size(max = 120) String razonSocial,
    @Size(max = 100) String contacto,
    @Email @Size(max = 120) String correo,
    @Size(max = 20) String telefono,
    @Size(max = 300) String direccion,
    Boolean activo
) {
}