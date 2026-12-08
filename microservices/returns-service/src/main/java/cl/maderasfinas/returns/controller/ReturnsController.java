package cl.maderasfinas.returns.controller;

import cl.maderasfinas.returns.dto.DespachoDto;
import cl.maderasfinas.returns.dto.ReturnRequestDto;
import cl.maderasfinas.returns.dto.ReturnResponseDto;
import cl.maderasfinas.returns.service.ReturnsService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ReturnsController {

    private final ReturnsService service;

    public ReturnsController(ReturnsService service) {
        this.service = service;
    }

    @GetMapping("/returns")
    public List<ReturnResponseDto> obtenerDevoluciones(
        @RequestParam(required = false) String pedidoId
    ) {
        return service.obtenerDevoluciones(pedidoId);
    }

    @GetMapping("/returns/{id}")
    public ReturnResponseDto obtenerDevolucion(
        @PathVariable String id
    ) {
        return service.obtenerDevolucion(id);
    }

    @PostMapping("/returns")
    public ResponseEntity<ReturnResponseDto> registrarDevolucion(
        @Valid @RequestBody ReturnRequestDto solicitud,
        @RequestHeader("Idempotency-Key") String claveIdempotencia,
        @AuthenticationPrincipal Jwt jwt
    ) {
        ReturnResponseDto respuesta = service.registrarDevolucion(
            solicitud,
            claveIdempotencia,
            jwt.getTokenValue(),
            jwt.getSubject()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @GetMapping("/shipments")
    public List<DespachoDto.Respuesta> obtenerDespachos() {
        return service.obtenerDespachos();
    }

    @GetMapping("/shipments/mine")
    public List<DespachoDto.Respuesta> obtenerMisDespachos(
        Authentication authentication
    ) {
        return service.obtenerDespachosDeCliente(authentication.getName());
    }

    @GetMapping("/shipments/{id}")
    public DespachoDto.Respuesta obtenerDespacho(
        @PathVariable String id
    ) {
        return service.obtenerDespacho(idDespacho(id));
    }

    @PostMapping("/shipments")
    @ResponseStatus(HttpStatus.CREATED)
    public DespachoDto.Respuesta crearDespacho(
        @Valid @RequestBody DespachoDto.Solicitud solicitud,
        @AuthenticationPrincipal Jwt jwt,
        Authentication authentication
    ) {
        boolean esCliente = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .anyMatch("ROLE_CLIENTE"::equals);

        return service.crearDespacho(
            solicitud,
            jwt.getTokenValue(),
            jwt.getSubject(),
            esCliente
        );
    }

    @PutMapping("/shipments/{id}")
    public DespachoDto.Respuesta actualizarDespacho(
        @PathVariable String id,
        @Valid @RequestBody DespachoDto.Actualizacion actualizacion,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.actualizarDespacho(
            idDespacho(id),
            actualizacion,
            jwt.getTokenValue()
        );
    }

    @DeleteMapping("/shipments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarDespacho(
        @PathVariable String id,
        @AuthenticationPrincipal Jwt jwt
    ) {
        service.eliminarDespacho(idDespacho(id), jwt.getTokenValue());
    }

    private static Long idDespacho(String valor) {
        if (valor == null || !valor.matches("DES-[1-9][0-9]*")) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Identificador de despacho inválido"
            );
        }

        try {
            return Long.parseLong(valor.substring("DES-".length()));
        } catch (NumberFormatException error) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Identificador de despacho fuera de rango"
            );
        }
    }
}
