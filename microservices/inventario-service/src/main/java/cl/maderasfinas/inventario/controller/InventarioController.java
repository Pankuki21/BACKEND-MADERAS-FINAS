package cl.maderasfinas.inventario.controller;

import cl.maderasfinas.inventario.dto.InventarioRequest;
import cl.maderasfinas.inventario.dto.InventarioResponse;
import cl.maderasfinas.inventario.service.InventarioService;
import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventarioController {

    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping
    public List<InventarioResponse> all() {
        return inventarioService.all()
            .stream()
            .map(InventarioResponse::desde)
            .toList();
    }

    @GetMapping("/{codigoProducto}")
    public InventarioResponse byCode(
        @PathVariable String codigoProducto
    ) {
        return InventarioResponse.desde(
            inventarioService.byCode(codigoProducto)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventarioResponse create(
        @Valid @RequestBody InventarioRequest request
    ) {
        return InventarioResponse.desde(
            inventarioService.create(request)
        );
    }

    @PutMapping("/{codigoProducto}")
    public InventarioResponse update(
        @PathVariable String codigoProducto,
        @Valid @RequestBody InventarioRequest request
    ) {
        return InventarioResponse.desde(
            inventarioService.update(codigoProducto, request)
        );
    }

    @DeleteMapping("/{codigoProducto}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String codigoProducto) {
        inventarioService.delete(codigoProducto);
    }
}