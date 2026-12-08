package cl.maderasfinas.catalogo.controller;

import cl.maderasfinas.catalogo.dto.StockInternoRequest;
import cl.maderasfinas.catalogo.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/internal/products")
public class InventarioInternoController {

    private final ProductoService productos;
    private final String claveServicios;

    public InventarioInternoController(
        ProductoService productos,
        @Value("${app.servicios.clave}") String claveServicios
    ) {
        this.productos = productos;
        this.claveServicios = claveServicios;
    }

    @PutMapping("/{codigo}/stock")
    public void actualizarStock(
        @PathVariable String codigo,
        @Valid @RequestBody StockInternoRequest solicitud,
        @RequestHeader(value = "X-Internal-Key", required = false) String clave
    ) {
        if (!claveServicios.equals(clave)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Servicio interno no autorizado"
            );
        }
        productos.actualizarStockInterno(codigo, solicitud.stock());
    }
}
