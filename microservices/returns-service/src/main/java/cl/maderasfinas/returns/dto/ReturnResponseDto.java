package cl.maderasfinas.returns.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ReturnResponseDto(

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

    List<ReturnItemResponseDto> articulos

) {

    public ReturnResponseDto {

        articulos = articulos == null

            ? List.of()

            : List.copyOf(articulos);

    }

    public record ReturnItemResponseDto(

        String codigo,

        String nombre,

        int cantidadComprada,

        int cantidadDevuelta,

        BigDecimal precioUnitario,

        BigDecimal subtotal,

        boolean stockRepuesto

    ) {}

}
