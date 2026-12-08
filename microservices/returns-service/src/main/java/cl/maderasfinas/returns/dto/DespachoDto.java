package cl.maderasfinas.returns.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class DespachoDto {

    private DespachoDto() {
    }

    public record Solicitud(
        @NotBlank
        @Size(max = 24)
        String ventaId,

        @NotBlank
        @Size(min = 5, max = 180)
        String direccion,

        @Size(max = 50)
        String piso,

        @NotBlank
        @Size(max = 80)
        String region,

        @NotBlank
        @Size(max = 80)
        String comuna,

        @Size(max = 250)
        String indicaciones,

        @Size(max = 80)
        String transportista,

        @Size(max = 80)
        String codigoSeguimiento
    ) {
    }

    public record Actualizacion(
        @NotBlank
        String estado,

        @Size(max = 80)
        String transportista,

        @Size(max = 80)
        String codigoSeguimiento,

        @Size(max = 250)
        String observacion
    ) {
    }

    public record Respuesta(
        String id,
        String ventaId,
        String cliente,
        String email,
        String direccion,
        String piso,
        String region,
        String comuna,
        String indicaciones,
        String transportista,
        String codigoSeguimiento,
        String estado,
        String observacion,
        Instant creadoEn,
        Instant actualizadoEn
    ) {
    }
}
