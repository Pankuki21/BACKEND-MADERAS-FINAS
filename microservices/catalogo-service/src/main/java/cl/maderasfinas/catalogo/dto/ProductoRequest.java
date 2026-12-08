package cl.maderasfinas.catalogo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductoRequest(
    @NotBlank @Size(max = 20) String codigo,
    @NotBlank @Size(max = 100) String nombre,
    @NotBlank @Size(max = 60) String categoria,
    @NotBlank @Size(max = 80) String material,
    @NotNull @Min(1) Integer tiempo,
    @NotNull @DecimalMin("0.0") @Digits(integer = 10, fraction = 2)
    BigDecimal precio,
    @NotNull @Min(0) Integer stock,
    @NotNull @Min(0) Integer stockCritico,
    @NotBlank @Size(max = 200) String imagen,
    @DecimalMin("0.0") @Digits(integer = 10, fraction = 2)
    BigDecimal precioAnterior
) {
    public ProductoRequest(
        String codigo,
        String nombre,
        String categoria,
        String material,
        Integer tiempo,
        BigDecimal precio,
        Integer stock,
        Integer stockCritico,
        String imagen
    ) {
        this(
            codigo,
            nombre,
            categoria,
            material,
            tiempo,
            precio,
            stock,
            stockCritico,
            imagen,
            null
        );
    }
}
