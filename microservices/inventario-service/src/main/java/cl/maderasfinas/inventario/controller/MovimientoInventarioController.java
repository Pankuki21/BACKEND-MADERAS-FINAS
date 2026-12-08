package cl.maderasfinas.inventario.controller;

import cl.maderasfinas.inventario.dto.MovimientoRequest;
import cl.maderasfinas.inventario.dto.MovimientoResponse;
import cl.maderasfinas.inventario.service.MovimientoInventarioService;
import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory/movements")
public class MovimientoInventarioController {

    private final MovimientoInventarioService movimientoService;

    public MovimientoInventarioController(
        MovimientoInventarioService movimientoService
    ) {
        this.movimientoService = movimientoService;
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
        @Valid @RequestBody MovimientoRequest request
    ) {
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