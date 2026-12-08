package cl.maderasfinas.ventas.controller;

import cl.maderasfinas.ventas.dto.VentasDtos.CarritoArticuloRequest;
import cl.maderasfinas.ventas.dto.VentasDtos.CarritoRequest;
import cl.maderasfinas.ventas.dto.VentasDtos.CarritoResponse;
import cl.maderasfinas.ventas.dto.VentasDtos.EstadoRequest;
import cl.maderasfinas.ventas.dto.VentasDtos.PagoResponse;
import cl.maderasfinas.ventas.dto.VentasDtos.VentaRequest;
import cl.maderasfinas.ventas.dto.VentasDtos.VentaResponse;
import cl.maderasfinas.ventas.service.VentasService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class VentasController {

    private final VentasService service;

    public VentasController(VentasService service) {
        this.service = service;
    }

    @GetMapping("/orders")
    public List<VentaResponse> listarVentas() {
        return service.listarVentas().stream()
            .map(VentaResponse::desde)
            .toList();
    }

    @GetMapping("/orders/{id}")
    public VentaResponse buscarVenta(
        @PathVariable String id,
        Authentication authentication
    ) {
        var venta = service.buscarVenta(limpiarId(id));
        if (tieneRol(authentication, "ROLE_CLIENTE")
            && !venta.getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Solo puedes consultar tus propias ventas"
            );
        }
        return VentaResponse.desde(venta);
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public VentaResponse crearVenta(
        @Valid @RequestBody VentaRequest request,
        Authentication authentication
    ) {
        boolean esCliente = tieneRol(authentication, "ROLE_CLIENTE");
        if (esCliente) {
            if (!request.email().equalsIgnoreCase(authentication.getName())) {
                throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo puedes comprar con tu propia cuenta"
                );
            }
            if (request.direccion() == null || request.direccion().isBlank()
                || request.region() == null || request.region().isBlank()
                || request.comuna() == null || request.comuna().isBlank()) {
                throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La dirección, región y comuna de despacho son obligatorias"
                );
            }
        }
        return VentaResponse.desde(service.crearVenta(request));
    }

    @PutMapping("/orders/{id}/status")
    public VentaResponse actualizarEstado(
        @PathVariable String id,
        @Valid @RequestBody EstadoRequest request,
        Authentication authentication
    ) {
        if (tieneRol(authentication, "ROLE_CLIENTE")
            && !"En preparación".equalsIgnoreCase(request.estado().trim())) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "El cliente no puede modificar el estado de la venta"
            );
        }
        var venta = service.buscarVenta(limpiarId(id));
        if (tieneRol(authentication, "ROLE_CLIENTE")
            && !venta.getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Solo puedes modificar tus propias ventas"
            );
        }
        return VentaResponse.desde(
            service.actualizarEstado(limpiarId(id), request.estado())
        );
    }

    @DeleteMapping("/orders/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarVenta(@PathVariable String id) {
        service.eliminarVenta(limpiarId(id));
    }

    @GetMapping("/payments/{ventaId}")
    public PagoResponse buscarPago(@PathVariable String ventaId) {
        return PagoResponse.desde(
            service.buscarPagoDeVenta(limpiarId(ventaId))
        );
    }

    @GetMapping("/cart")
    public CarritoResponse obtenerCarrito(Authentication authentication) {
        return CarritoResponse.desde(
            service.obtenerCarrito(authentication.getName())
        );
    }

    @PutMapping("/cart")
    public CarritoResponse reemplazarCarrito(
        @Valid @RequestBody CarritoRequest request,
        Authentication authentication
    ) {
        return CarritoResponse.desde(
            service.reemplazarCarrito(authentication.getName(), request)
        );
    }

    @PostMapping("/cart/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CarritoResponse agregarAlCarrito(
        @Valid @RequestBody CarritoArticuloRequest request,
        Authentication authentication
    ) {
        return CarritoResponse.desde(
            service.agregarAlCarrito(authentication.getName(), request)
        );
    }

    @PutMapping("/cart/items/{codigo}")
    public CarritoResponse actualizarCantidad(
        @PathVariable String codigo,
        @Valid @RequestBody CarritoArticuloRequest request,
        Authentication authentication
    ) {
        return CarritoResponse.desde(
            service.actualizarCantidad(
                authentication.getName(), codigo, request
            )
        );
    }

    @DeleteMapping("/cart/items/{codigo}")
    public CarritoResponse quitarDelCarrito(
        @PathVariable String codigo,
        Authentication authentication
    ) {
        return CarritoResponse.desde(
            service.quitarDelCarrito(authentication.getName(), codigo)
        );
    }

    @DeleteMapping("/cart")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void vaciarCarrito(Authentication authentication) {
        service.vaciarCarrito(authentication.getName());
    }

    private static Long limpiarId(String id) {
        try {
            return Long.parseLong(
                id.toUpperCase(Locale.ROOT).replace("PED-", "")
            );
        } catch (NumberFormatException error) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Identificador inválido"
            );
        }
    }

    private static boolean tieneRol(
        Authentication authentication,
        String rol
    ) {
        return authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .anyMatch(rol::equals);
    }
}
