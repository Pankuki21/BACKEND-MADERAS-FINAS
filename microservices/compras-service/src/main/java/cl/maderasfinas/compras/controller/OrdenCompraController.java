package cl.maderasfinas.compras.controller;

import cl.maderasfinas.compras.dto.OrdenCompraRequest;
import cl.maderasfinas.compras.dto.OrdenCompraResponse;
import cl.maderasfinas.compras.service.OrdenCompraService;
import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/purchases")
public class OrdenCompraController {

    private final OrdenCompraService ordenCompraService;

    public OrdenCompraController(
        OrdenCompraService ordenCompraService
    ) {
        this.ordenCompraService = ordenCompraService;
    }

    @GetMapping
    public List<OrdenCompraResponse> all() {
        return ordenCompraService.all()
            .stream()
            .map(OrdenCompraResponse::desde)
            .toList();
    }

    @GetMapping("/{id}")
    public OrdenCompraResponse byId(@PathVariable Long id) {
        return OrdenCompraResponse.desde(
            ordenCompraService.byId(id)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdenCompraResponse create(
        @Valid @RequestBody OrdenCompraRequest request
    ) {
        return OrdenCompraResponse.desde(
            ordenCompraService.create(request)
        );
    }

    @PutMapping("/{id}")
    public OrdenCompraResponse update(
        @PathVariable Long id,
        @Valid @RequestBody OrdenCompraRequest request
    ) {
        return OrdenCompraResponse.desde(
            ordenCompraService.update(id, request)
        );
    }

    @PutMapping("/{id}/receipt")
    public OrdenCompraResponse recibir(@PathVariable Long id) {
        return OrdenCompraResponse.desde(ordenCompraService.recibir(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        ordenCompraService.delete(id);
    }
}
