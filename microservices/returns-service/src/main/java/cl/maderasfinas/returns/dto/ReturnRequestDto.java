package cl.maderasfinas.returns.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ReturnRequestDto(

    @NotBlank(
        message = "El pedido es obligatorio"
    )
    @Pattern(
        regexp = "^PED-[1-9][0-9]*$",
        message = "El formato del pedido debe ser PED-ID"
    )
    @Size(max = 24)
    String pedidoId,

    @NotBlank(
        message = "El motivo es obligatorio"
    )
    @Size(
        min = 5,
        max = 500,
        message = "El motivo debe contener entre 5 y 500 caracteres"
    )
    String motivo,

    @NotEmpty(
        message = "Debes seleccionar al menos un producto"
    )
    @Size(
        max = 100,
        message = "La devolucion admite hasta 100 lineas"
    )
    @Valid
    List<@NotNull ReturnItemDto> articulos

) {

    public record ReturnItemDto(

        @NotBlank(
            message = "El codigo del producto es obligatorio"
        )
        @Size(max = 20)
        String codigo,

        @NotNull(
            message = "La cantidad es obligatoria"
        )
        @Positive(
            message = "La cantidad debe ser mayor que cero"
        )
        Integer cantidad,

        @NotNull(
            message = "Debes indicar si corresponde reponer stock"
        )
        Boolean reponerStock

    ) {}

}
