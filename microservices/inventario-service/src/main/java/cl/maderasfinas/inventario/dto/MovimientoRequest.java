package cl.maderasfinas.inventario.dto;

import cl.maderasfinas.inventario.model.TipoMovimiento;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovimientoRequest(
    @NotBlank @Size(max = 20) String codigoProducto,
    @NotNull TipoMovimiento tipo,
    @NotNull @Min(0) Integer cantidad,
    @Size(max = 250) String motivo
) {
}