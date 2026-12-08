package cl.maderasfinas.inventario.controller;

import cl.maderasfinas.inventario.dto.MovimientoRequest;
import cl.maderasfinas.inventario.dto.MovimientoResponse;
import cl.maderasfinas.inventario.service.MovimientoInventarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory/movements")
public class MovimientoInventarioController {

    private final MovimientoInventarioService movimientoService;
    private final String claveServicios;

    public MovimientoInventarioController(
        MovimientoInventarioService movimientoService,
        @Value("${app.servicios.clave}") String claveServicios
    ) {
        this.movimientoService = movimientoService;
        this.claveServicios = claveServicios;
    }

    @GetMapping
    public List<MovimientoResponse> all() {
        return movimientoService.all()
            .stream()
            .map(MovimientoResponse::desde)
            .toList();
    }

    @GetMapping("/{id}")
    public MovimientoResponse byId(@PathVariable Long id) {
        return MovimientoResponse.desde(movimientoService.byId(id));
    }

    @GetMapping("/product/{codigoProducto}")
    public List<MovimientoResponse> byProduct(
        @PathVariable String codigoProducto
    ) {
        return movimientoService.byProduct(codigoProducto)
            .stream()
            .map(MovimientoResponse::desde)
            .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoResponse create(
        @Valid @RequestBody MovimientoRequest request,
        Authentication authentication,
        @RequestHeader(value = "X-Internal-Key", required = false) String claveInterna
    ) {
        boolean esAdmin = authentication != null
            && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
        boolean servicioAutorizado = claveServicios.equals(claveInterna)
            && request.referencia() != null
            && !request.referencia().isBlank()
            && (request.tipo() == cl.maderasfinas.inventario.model.TipoMovimiento.SALIDA
                || request.tipo() == cl.maderasfinas.inventario.model.TipoMovimiento.ENTRADA);
        if (!esAdmin && !servicioAutorizado) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Solo administración o un servicio autorizado puede registrar movimientos"
            );
        }
        return MovimientoResponse.desde(
            movimientoService.create(request)
        );
    }

    @PutMapping("/{id}")
    public MovimientoResponse update(
        @PathVariable Long id,
        @Valid @RequestBody MovimientoRequest request
    ) {
        return MovimientoResponse.desde(
            movimientoService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        movimientoService.delete(id);
    }
}
