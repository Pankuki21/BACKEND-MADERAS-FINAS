package cl.maderasfinas.compras.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record DetalleCompraRequest(
    @NotBlank @Size(max = 20) String codigoProducto,
    @NotBlank @Size(max = 120) String descripcion,
    @NotNull @Min(1) Integer cantidad,
    @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2)
    BigDecimal costoUnitario
) {
}