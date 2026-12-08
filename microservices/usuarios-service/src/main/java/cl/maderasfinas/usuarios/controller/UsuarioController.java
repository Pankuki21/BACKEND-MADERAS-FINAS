package cl.maderasfinas.usuarios.controller;

import cl.maderasfinas.usuarios.dto.UsuarioRequest;
import cl.maderasfinas.usuarios.dto.UsuarioResponse;
import cl.maderasfinas.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponse> all() {
        return usuarioService.all()
            .stream()
            .map(UsuarioResponse::desde)
            .toList();
    }

    @GetMapping("/{id}")
    public UsuarioResponse byId(@PathVariable Long id) {
        return UsuarioResponse.desde(usuarioService.byId(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse create(
        @Valid @RequestBody UsuarioRequest request
    ) {
        return UsuarioResponse.desde(usuarioService.create(request));
    }

    @PutMapping("/{id}")
    public UsuarioResponse update(
        @PathVariable Long id,
        @Valid @RequestBody UsuarioRequest request
    ) {
        return UsuarioResponse.desde(
            usuarioService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        usuarioService.delete(id);
    }
}