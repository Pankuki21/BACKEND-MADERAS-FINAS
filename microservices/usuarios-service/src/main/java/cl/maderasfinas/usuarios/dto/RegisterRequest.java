package cl.maderasfinas.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank String run,
    @NotBlank @Size(max = 50) String nombre,
    @NotBlank @Size(max = 100) String apellidos,
    @NotBlank @Email @Size(max = 120) String email,
    @NotBlank @Size(min = 8, max = 72) String password,
    @Size(max = 20) String telefono,
    @NotBlank @Size(max = 60) String region,
    @NotBlank @Size(max = 60) String comuna,
    @NotBlank @Size(max = 300) String direccion
) {
}