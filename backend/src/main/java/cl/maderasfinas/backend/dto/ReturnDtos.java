package cl.maderasfinas.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import cl.maderasfinas.backend.model.ProductReturn;

public final class ReturnDtos {

    private ReturnDtos() {}

    // SOLICITUD DE DEVOLUCION

    public record ReturnRequest(

        @NotBlank
        @Pattern(regexp = "^PED-[1-9][0-9]*$")
        @Size(max = 24)
        String pedidoId,

        @NotBlank
        @Size(min = 5, max = 500)
        String motivo,

        @NotEmpty
        @Size(max = 100)
        @Valid
        List<@NotNull ReturnItemRequest> articulos

    ) {}

    // PRODUCTO SOLICITADO PARA DEVOLUCION

    public record ReturnItemRequest(

        @NotBlank
        @Size(max = 20)
        String codigo,

        @NotNull
        @Positive
        Integer cantidad,

        @NotNull
        Boolean reponerStock

    ) {}

    // RESPUESTA DE DEVOLUCION

    public record ReturnResponse(

        String id,

        String pedidoId,

        String cliente,

        String motivo,

        String estado,

        String tipoDevolucion,

        long totalUnidades,

        long unidadesRepuestas,

        BigDecimal montoDevolucion,

        String moneda,

        String registradoPor,

        Instant fechaRegistro,

        List<ReturnItemResponse> articulos

    ) {

        public ReturnResponse {

            articulos = articulos == null

                ? List.of()

                : List.copyOf(articulos);

        }

        // CONVERTIR ENTIDAD A DTO

        public static ReturnResponse from(
            ProductReturn devolucion
        ) {

            return new ReturnResponse(

                "DEV-" + devolucion.getId(),

                "PED-" + devolucion.getPedido().getId(),

                devolucion.getCliente(),

                devolucion.getMotivo(),

                devolucion.getEstado(),

                devolucion.getTipoDevolucion(),

                devolucion.getTotalUnidades(),

                devolucion.getUnidadesRepuestas(),

                devolucion.getMontoDevolucion(),

                "CLP",

                devolucion.getRegistradoPor(),

                devolucion.getFechaRegistro(),

                devolucion.getArticulos()

                    .stream()

                    .map(ReturnItemResponse::from)

                    .toList()

            );

        }

    }

    // DETALLE DE PRODUCTO DEVUELTO

    public record ReturnItemResponse(

        String codigo,

        String nombre,

        int cantidadComprada,

        int cantidadDevuelta,

        BigDecimal precioUnitario,

        BigDecimal subtotal,

        boolean stockRepuesto

    ) {

        public static ReturnItemResponse from(
            ProductReturn.ReturnLine articulo
        ) {

            return new ReturnItemResponse(

                articulo.getCodigo(),

                articulo.getNombre(),

                articulo.getCantidadComprada(),

                articulo.getCantidadDevuelta(),

                articulo.getPrecioUnitario(),

                articulo.getSubtotal(),

                articulo.isStockRepuesto()

            );
        }
    }
}
