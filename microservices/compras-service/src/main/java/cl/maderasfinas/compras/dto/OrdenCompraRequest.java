package cl.maderasfinas.compras.dto;

import cl.maderasfinas.compras.model.EstadoCompra;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OrdenCompraRequest(
    @NotBlank @Size(max = 30) String numero,
    @NotNull Long proveedorId,
    EstadoCompra estado,
    @NotEmpty List<@Valid DetalleCompraRequest> detalles
) {
}