package cl.maderasfinas.backend.controller;

import cl.maderasfinas.backend.dto.ReturnDtos.ReturnRequest;
import cl.maderasfinas.backend.dto.ReturnDtos.ReturnResponse;
import cl.maderasfinas.backend.service.ProductReturnService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/internal/returns")
public class ProductReturnController {

    private final ProductReturnService service;

    public ProductReturnController(
        ProductReturnService service
    ) {

        this.service = service;

    }

    // CONSULTAR DEVOLUCIONES

    @GetMapping
    public List<ReturnResponse> all(

        @RequestParam(required = false)
        String pedidoId,

        Authentication authentication

    ) {

        validarAdministrador(authentication);

        return service.all(pedidoId);

    }

    // CONSULTAR DEVOLUCION POR ID

    @GetMapping("/{id}")
    public ReturnResponse byId(

        @PathVariable String id,

        Authentication authentication

    ) {

        validarAdministrador(authentication);

        return service.byId(id);

    }

    // REGISTRAR DEVOLUCION

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReturnResponse create(

        @Valid
        @RequestBody
        ReturnRequest solicitud,

        @RequestHeader("Idempotency-Key")
        String claveIdempotencia,

        Authentication authentication

    ) {

        validarAdministrador(authentication);

        return service.create(

            solicitud,

            claveIdempotencia,

            authentication.getName()

        );

    }

    // VALIDAR PERMISOS DE ADMINISTRADOR

    private void validarAdministrador(
        Authentication authentication
    ) {

        if (
            authentication == null ||
            !authentication.isAuthenticated()
        ) {

            throw new ResponseStatusException(

                HttpStatus.UNAUTHORIZED,

                "Debes iniciar sesion"

            );

        }

        boolean administrador =
            authentication.getAuthorities()

                .stream()

                .anyMatch(autoridad ->

                    "ROLE_ADMIN".equals(
                        autoridad.getAuthority()
                    )

                );

        if (!administrador) {

            throw new ResponseStatusException(

                HttpStatus.FORBIDDEN,

                "Solo los administradores pueden gestionar devoluciones"
            );
        }
    }
}
