package cl.maderasfinas.inventario.service;

import cl.maderasfinas.inventario.dto.InventarioRequest;
import cl.maderasfinas.inventario.model.Inventario;
import cl.maderasfinas.inventario.model.MovimientoInventario;
import cl.maderasfinas.inventario.model.TipoMovimiento;
import cl.maderasfinas.inventario.repository.InventarioRepository;
import cl.maderasfinas.inventario.repository.MovimientoInventarioRepository;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventarioService {

    private final InventarioRepository inventarios;
    private final MovimientoInventarioRepository movimientos;

    public InventarioService(
        InventarioRepository inventarios,
        MovimientoInventarioRepository movimientos
    ) {
        this.inventarios = inventarios;
        this.movimientos = movimientos;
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
            return inventarios.saveAndFlush(new Inventario(
                codigo,
                request.stockActual(),
                request.stockCritico()
            ));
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

        return inventarios.saveAndFlush(inventario);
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

        inventarios.delete(inventario);
        inventarios.flush();
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}