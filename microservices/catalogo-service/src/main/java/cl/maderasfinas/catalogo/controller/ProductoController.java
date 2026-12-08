package cl.maderasfinas.catalogo.controller;

import cl.maderasfinas.catalogo.dto.ProductoRequest;
import cl.maderasfinas.catalogo.dto.ProductoResponse;
import cl.maderasfinas.catalogo.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoResponse> all() {
        return productoService.all()
            .stream()
            .map(ProductoResponse::desde)
            .toList();
    }

    @GetMapping("/offers")
    public List<ProductoResponse> ofertas() {
        return productoService.ofertas()
            .stream()
            .map(ProductoResponse::desde)
            .toList();
    }

    @GetMapping("/{codigo}")
    public ProductoResponse byCode(@PathVariable String codigo) {
        return ProductoResponse.desde(
            productoService.byCode(codigo)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse create(
        @Valid @RequestBody ProductoRequest request
    ) {
        return ProductoResponse.desde(
            productoService.create(request)
        );
    }

    @PutMapping("/{codigo}")
    public ProductoResponse update(
        @PathVariable String codigo,
        @Valid @RequestBody ProductoRequest request
    ) {
        return ProductoResponse.desde(
            productoService.update(codigo, request)
        );
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String codigo) {
        productoService.delete(codigo);
    }
}
