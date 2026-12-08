package cl.maderasfinas.catalogo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockInternoRequest(
    @NotNull @Min(0) Integer stock
) {
}
