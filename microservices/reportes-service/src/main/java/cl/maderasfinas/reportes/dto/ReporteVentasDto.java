package cl.maderasfinas.reportes.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ReporteVentasDto(
    LocalDate desde,
    LocalDate hasta,
    Instant fechaGeneracion,
    String moneda,

    long totalPedidos,
    long pedidosPendientes,
    long pedidosEnPreparacion,
    long pedidosDespachados,
    long pedidosEntregados,
    long pedidosAnulados,

    long unidadesVendidas,
    BigDecimal montoTotalVentas,
    BigDecimal montoEntregado,
    BigDecimal montoAnulado,
    BigDecimal ticketPromedio,

    long totalPagos,
    long pagosAprobados,
    long pagosPendientes,
    long pagosRechazados,
    BigDecimal montoPagosAprobados,
    BigDecimal montoPagosPendientes,
    BigDecimal montoPagosRechazados,

    List<VentaDiaria> ventasPorDia,
    List<ProductoVendido> productosMasVendidos,
    List<EstadoPedido> pedidosPorEstado,
    List<EstadoPago> pagosPorEstado
) {
    public record VentaDiaria(
        LocalDate fecha,
        long cantidadPedidos,
        long unidadesVendidas,
        BigDecimal montoTotal
    ) {
    }

    public record ProductoVendido(
        String codigo,
        String nombre,
        long cantidadVendida,
        BigDecimal montoTotal
    ) {
    }

    public record EstadoPedido(
        String estado,
        long cantidad,
        BigDecimal montoTotal
    ) {
    }

    public record EstadoPago(
        String estado,
        long cantidad,
        BigDecimal montoTotal
    ) {
    }
}