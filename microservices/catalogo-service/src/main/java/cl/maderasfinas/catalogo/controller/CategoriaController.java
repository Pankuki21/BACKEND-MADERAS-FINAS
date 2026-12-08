package cl.maderasfinas.catalogo.controller;

import cl.maderasfinas.catalogo.dto.CategoriaRequest;
import cl.maderasfinas.catalogo.dto.CategoriaResponse;
import cl.maderasfinas.catalogo.service.CategoriaService;
import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<CategoriaResponse> all() {
        return categoriaService.all()
            .stream()
            .map(CategoriaResponse::desde)
            .toList();
    }

    @GetMapping("/{id}")
    public CategoriaResponse byId(@PathVariable Long id) {
        return CategoriaResponse.desde(categoriaService.byId(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse create(
        @Valid @RequestBody CategoriaRequest request
    ) {
        return CategoriaResponse.desde(
            categoriaService.create(request)
        );
    }

    @PutMapping("/{id}")
    public CategoriaResponse update(
        @PathVariable Long id,
        @Valid @RequestBody CategoriaRequest request
    ) {
        return CategoriaResponse.desde(
            categoriaService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        categoriaService.delete(id);
    }
}