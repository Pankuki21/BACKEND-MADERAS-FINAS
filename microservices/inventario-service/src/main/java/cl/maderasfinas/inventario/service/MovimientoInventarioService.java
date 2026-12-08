package cl.maderasfinas.inventario.service;

import cl.maderasfinas.inventario.dto.MovimientoRequest;
import cl.maderasfinas.inventario.model.Inventario;
import cl.maderasfinas.inventario.model.MovimientoInventario;
import cl.maderasfinas.inventario.model.TipoMovimiento;
import cl.maderasfinas.inventario.repository.InventarioRepository;
import cl.maderasfinas.inventario.repository.MovimientoInventarioRepository;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClient;

@Service
public class MovimientoInventarioService {

    private final InventarioRepository inventarios;
    private final MovimientoInventarioRepository movimientos;
    private final RestClient catalogoClient;
    private final String claveServicios;

    @Autowired
    public MovimientoInventarioService(
        InventarioRepository inventarios,
        MovimientoInventarioRepository movimientos,
        @Value("${app.catalogo.base-url}") String catalogoBaseUrl,
        @Value("${app.servicios.clave}") String claveServicios
    ) {
        this.inventarios = inventarios;
        this.movimientos = movimientos;
        this.catalogoClient = RestClient.builder().baseUrl(catalogoBaseUrl).build();
        this.claveServicios = claveServicios;
    }

    public MovimientoInventarioService(
        InventarioRepository inventarios,
        MovimientoInventarioRepository movimientos
    ) {
        this(inventarios, movimientos, "http://127.0.0.1:1", "");
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventario> all() {
        return movimientos.findAllByOrderByFechaMovimientoDesc();
    }

    @Transactional(readOnly = true)
    public MovimientoInventario byId(Long id) {
        return movimientos.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Movimiento no encontrado"
            ));
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventario> byProduct(String codigoProducto) {
        return movimientos
            .findByCodigoProductoIgnoreCaseOrderByIdDesc(
                limpiar(codigoProducto)
            );
    }

    @Transactional
    public MovimientoInventario create(MovimientoRequest request) {
        String referencia = limpiar(request.referencia());
        if (!referencia.isBlank()) {
            var existente = movimientos.findByReferencia(referencia);
            if (existente.isPresent()) {
                MovimientoInventario guardado = existente.get();
                if (!guardado.getCodigoProducto().equalsIgnoreCase(limpiar(request.codigoProducto()))
                    || guardado.getTipo() != request.tipo()
                    || guardado.getCantidad() != request.cantidad()) {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "La referencia ya se usó para otro movimiento"
                    );
                }
                return guardado;
            }
        }

        Inventario inventario = buscarInventarioParaActualizar(
            request.codigoProducto()
        );

        int stockAnterior = inventario.getStockActual();
        int stockPosterior = calcularStock(
            stockAnterior,
            request.tipo(),
            request.cantidad()
        );

        inventario.actualizarStock(stockPosterior);

        MovimientoInventario movimiento = new MovimientoInventario(
            inventario.getCodigoProducto(),
            request.tipo(),
            request.cantidad(),
            stockAnterior,
            stockPosterior,
            request.motivo(),
            referencia.isBlank() ? null : referencia
        );

        inventarios.saveAndFlush(inventario);
        MovimientoInventario guardado = movimientos.saveAndFlush(movimiento);
        sincronizarCatalogo(inventario.getCodigoProducto(), stockPosterior);
        return guardado;
    }

    @Transactional
    public MovimientoInventario update(
        Long id,
        MovimientoRequest request
    ) {
        MovimientoInventario movimiento = byId(id);

        if (!movimiento.getCodigoProducto().equalsIgnoreCase(
            limpiar(request.codigoProducto())
        )) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se puede cambiar el producto de un movimiento"
            );
        }

        if (movimientos.existsByCodigoProductoIgnoreCaseAndIdGreaterThan(
            movimiento.getCodigoProducto(),
            id
        )) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se puede editar el movimiento más reciente del producto"
            );
        }

        Inventario inventario = buscarInventarioParaActualizar(
            movimiento.getCodigoProducto()
        );

        if (inventario.getStockActual() != movimiento.getStockPosterior()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El stock cambió después de este movimiento"
            );
        }

        int stockAnterior = movimiento.getStockAnterior();
        int stockPosterior = calcularStock(
            stockAnterior,
            request.tipo(),
            request.cantidad()
        );

        inventario.actualizarStock(stockPosterior);
        movimiento.actualizar(
            request.tipo(),
            request.cantidad(),
            stockAnterior,
            stockPosterior,
            request.motivo()
        );

        inventarios.saveAndFlush(inventario);
        MovimientoInventario guardado = movimientos.saveAndFlush(movimiento);
        sincronizarCatalogo(inventario.getCodigoProducto(), stockPosterior);
        return guardado;
    }

    @Transactional
    public void delete(Long id) {
        MovimientoInventario movimiento = byId(id);

        if (movimientos.existsByCodigoProductoIgnoreCaseAndIdGreaterThan(
            movimiento.getCodigoProducto(),
            id
        )) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se puede eliminar el movimiento más reciente del producto"
            );
        }

        Inventario inventario = buscarInventarioParaActualizar(
            movimiento.getCodigoProducto()
        );

        if (inventario.getStockActual() != movimiento.getStockPosterior()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El stock cambió después de este movimiento"
            );
        }

        inventario.actualizarStock(movimiento.getStockAnterior());
        inventarios.saveAndFlush(inventario);

        sincronizarCatalogo(
            inventario.getCodigoProducto(),
            movimiento.getStockAnterior()
        );

        movimientos.delete(movimiento);
        movimientos.flush();
    }

    private Inventario buscarInventarioParaActualizar(String codigo) {
        return inventarios.buscarParaActualizar(limpiar(codigo))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No existe inventario para ese producto"
            ));
    }

    private void sincronizarCatalogo(String codigo, int stock) {
        if (claveServicios == null || claveServicios.isBlank()) {
            return;
        }
        try {
            catalogoClient.put()
                .uri("/api/v1/internal/products/{codigo}/stock", codigo)
                .header("X-Internal-Key", claveServicios)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("stock", stock))
                .retrieve()
                .toBodilessEntity();
        } catch (Exception error) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo sincronizar el stock del catálogo",
                error
            );
        }
    }

    private int calcularStock(
        int stockAnterior,
        TipoMovimiento tipo,
        int cantidad
    ) {
        if (tipo == null || cantidad < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El tipo y la cantidad del movimiento son obligatorios"
            );
        }

        return switch (tipo) {
            case ENTRADA -> {
                if (cantidad < 1) {
                    throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Una entrada debe ser mayor que cero"
                    );
                }

                try {
                    yield Math.addExact(stockAnterior, cantidad);
                } catch (ArithmeticException error) {
                    throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La entrada supera el límite de stock"
                    );
                }
            }

            case SALIDA -> {
                if (cantidad < 1) {
                    throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Una salida debe ser mayor que cero"
                    );
                }

                if (cantidad > stockAnterior) {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente"
                    );
                }

                yield stockAnterior - cantidad;
            }

            case AJUSTE -> cantidad;
        };
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
