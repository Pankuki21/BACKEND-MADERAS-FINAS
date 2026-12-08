package cl.maderasfinas.inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InventarioRequest(
    @NotBlank @Size(max = 20) String codigoProducto,
    @NotNull @Min(0) Integer stockActual,
    @NotNull @Min(0) Integer stockCritico
) {
}