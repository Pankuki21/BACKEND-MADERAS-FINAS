package cl.maderasfinas.reportes.controller;

import cl.maderasfinas.reportes.dto.ReporteGuardadoDto;
import cl.maderasfinas.reportes.dto.ReporteVentasDto;
import cl.maderasfinas.reportes.dto.ReporteVentasDto.EstadoPago;
import cl.maderasfinas.reportes.dto.ReporteVentasDto.EstadoPedido;
import cl.maderasfinas.reportes.dto.ReporteVentasDto.ProductoVendido;
import cl.maderasfinas.reportes.dto.ReporteVentasDto.VentaDiaria;
import cl.maderasfinas.reportes.service.ReportesService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportesController {

    private final ReportesService service;

    public ReportesController(ReportesService service) {
        this.service = service;
    }

    @GetMapping("/sales")
    public ReporteVentasDto reporteVentas(
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate desde,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate hasta,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.generarReporte(desde, hasta, jwt.getTokenValue());
    }

    @GetMapping("/sales/daily")
    public List<VentaDiaria> ventasDiarias(
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate desde,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate hasta,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.generarReporte(desde, hasta, jwt.getTokenValue())
            .ventasPorDia();
    }

    @GetMapping("/sales/products")
    public List<ProductoVendido> productosMasVendidos(
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate desde,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate hasta,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.generarReporte(desde, hasta, jwt.getTokenValue())
            .productosMasVendidos();
    }

    @GetMapping("/sales/status")
    public List<EstadoPedido> pedidosPorEstado(
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate desde,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate hasta,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.generarReporte(desde, hasta, jwt.getTokenValue())
            .pedidosPorEstado();
    }

    @GetMapping("/payments/status")
    public List<EstadoPago> pagosPorEstado(
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate desde,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate hasta,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.generarReporte(desde, hasta, jwt.getTokenValue())
            .pagosPorEstado();
    }

    @PostMapping("/history")
    @ResponseStatus(HttpStatus.CREATED)
    public ReporteGuardadoDto guardarReporte(
        @RequestParam String nombre,
        @RequestParam(required = false) String descripcion,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate desde,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate hasta,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.generarYGuardar(
            nombre,
            descripcion,
            desde,
            hasta,
            jwt.getTokenValue()
        );
    }

    @GetMapping("/history")
    public List<ReporteGuardadoDto> listarReportesGuardados() {
        return service.listarGuardados();
    }

    @GetMapping("/history/{id}")
    public ReporteGuardadoDto buscarReporteGuardado(
        @PathVariable Long id
    ) {
        return service.buscarGuardado(id);
    }

    @PutMapping("/history/{id}")
    public ReporteGuardadoDto actualizarReporteGuardado(
        @PathVariable Long id,
        @Valid @RequestBody ReporteGuardadoDto.SolicitudNombre solicitud
    ) {
        return service.actualizarGuardado(id, solicitud);
    }

    @DeleteMapping("/history/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarReporteGuardado(@PathVariable Long id) {
        service.eliminarGuardado(id);
    }
}