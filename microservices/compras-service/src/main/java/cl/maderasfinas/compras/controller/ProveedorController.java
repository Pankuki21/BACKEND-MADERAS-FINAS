package cl.maderasfinas.compras.controller;

import cl.maderasfinas.compras.dto.ProveedorRequest;
import cl.maderasfinas.compras.dto.ProveedorResponse;
import cl.maderasfinas.compras.service.ProveedorService;
import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/suppliers")
public class ProveedorController {

    private final ProveedorService proveedorService;

    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @GetMapping
    public List<ProveedorResponse> all() {
        return proveedorService.all()
            .stream()
            .map(ProveedorResponse::desde)
            .toList();
    }

    @GetMapping("/{id}")
    public ProveedorResponse byId(@PathVariable Long id) {
        return ProveedorResponse.desde(proveedorService.byId(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProveedorResponse create(
        @Valid @RequestBody ProveedorRequest request
    ) {
        return ProveedorResponse.desde(
            proveedorService.create(request)
        );
    }

    @PutMapping("/{id}")
    public ProveedorResponse update(
        @PathVariable Long id,
        @Valid @RequestBody ProveedorRequest request
    ) {
        return ProveedorResponse.desde(
            proveedorService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        proveedorService.delete(id);
    }
}