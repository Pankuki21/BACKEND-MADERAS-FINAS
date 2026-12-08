package cl.maderasfinas.inventario.service;

import cl.maderasfinas.inventario.dto.InventarioRequest;
import cl.maderasfinas.inventario.model.Inventario;
import cl.maderasfinas.inventario.model.MovimientoInventario;
import cl.maderasfinas.inventario.model.TipoMovimiento;
import cl.maderasfinas.inventario.repository.InventarioRepository;
import cl.maderasfinas.inventario.repository.MovimientoInventarioRepository;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventarioService {

    private final InventarioRepository inventarios;
    private final MovimientoInventarioRepository movimientos;
    private final RestClient catalogoClient;
    private final String claveServicios;

    @Autowired
    public InventarioService(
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

    public InventarioService(
        InventarioRepository inventarios,
        MovimientoInventarioRepository movimientos
    ) {
        this(inventarios, movimientos, "http://127.0.0.1:1", "");
    }

    @Transactional(readOnly = true)
    public List<Inventario> all() {
        return inventarios.findAll()
            .stream()
            .sorted((a, b) ->
                a.getCodigoProducto().compareToIgnoreCase(
                    b.getCodigoProducto()
                )
            )
            .toList();
    }

    @Transactional(readOnly = true)
    public Inventario byCode(String codigoProducto) {
        return inventarios
            .findByCodigoProductoIgnoreCase(limpiar(codigoProducto))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Inventario no encontrado"
            ));
    }

    @Transactional
    public Inventario create(InventarioRequest request) {
        String codigo = limpiar(request.codigoProducto());

        if (inventarios.existsByCodigoProductoIgnoreCase(codigo)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe inventario para ese producto"
            );
        }

        try {
            Inventario guardado = inventarios.saveAndFlush(new Inventario(
                codigo,
                request.stockActual(),
                request.stockCritico()
            ));
            sincronizarCatalogo(codigo, guardado.getStockActual());
            return guardado;
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No fue posible crear el inventario"
            );
        }
    }

    @Transactional
    public Inventario update(
        String codigoProducto,
        InventarioRequest request
    ) {
        String codigo = limpiar(codigoProducto);

        if (!codigo.equalsIgnoreCase(
            limpiar(request.codigoProducto())
        )) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El código del producto no se puede cambiar"
            );
        }

        Inventario inventario = inventarios
            .buscarParaActualizar(codigo)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Inventario no encontrado"
            ));

        int stockAnterior = inventario.getStockActual();
        int stockNuevo = request.stockActual();

        if (stockNuevo != stockAnterior) {
            inventario.actualizarStock(stockNuevo);

            movimientos.save(new MovimientoInventario(
                inventario.getCodigoProducto(),
                TipoMovimiento.AJUSTE,
                stockNuevo,
                stockAnterior,
                stockNuevo,
                "Ajuste manual desde el CRUD de inventario"
            ));
        }

        inventario.actualizar(
            stockNuevo,
            request.stockCritico()
        );

        Inventario guardado = inventarios.saveAndFlush(inventario);
        sincronizarCatalogo(codigo, guardado.getStockActual());
        return guardado;
    }

    @Transactional
    public void delete(String codigoProducto) {
        Inventario inventario = inventarios
            .buscarParaActualizar(limpiar(codigoProducto))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Inventario no encontrado"
            ));

        if (movimientos.existsByCodigoProductoIgnoreCase(
            inventario.getCodigoProducto()
        )) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede eliminar inventario con movimientos registrados"
            );
        }

        if (inventario.getStockActual() != 0) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El stock debe quedar en cero antes de eliminar el registro"
            );
        }

        sincronizarCatalogo(inventario.getCodigoProducto(), 0);

        inventarios.delete(inventario);
        inventarios.flush();
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private void sincronizarCatalogo(String codigo, int stock) {
        if (claveServicios == null || claveServicios.isBlank()) return;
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
}
