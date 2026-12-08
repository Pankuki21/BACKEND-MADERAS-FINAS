package cl.maderasfinas.compras.service;

import cl.maderasfinas.compras.dto.DetalleCompraRequest;
import cl.maderasfinas.compras.dto.OrdenCompraRequest;
import cl.maderasfinas.compras.client.InventarioClient;
import cl.maderasfinas.compras.model.DetalleCompra;
import cl.maderasfinas.compras.model.EstadoCompra;
import cl.maderasfinas.compras.model.OrdenCompra;
import cl.maderasfinas.compras.model.Proveedor;
import cl.maderasfinas.compras.repository.OrdenCompraRepository;
import cl.maderasfinas.compras.repository.ProveedorRepository;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrdenCompraService {

    private final OrdenCompraRepository ordenes;
    private final ProveedorRepository proveedores;
    private final InventarioClient inventario;

    @Autowired
    public OrdenCompraService(
        OrdenCompraRepository ordenes,
        ProveedorRepository proveedores,
        InventarioClient inventario
    ) {
        this.ordenes = ordenes;
        this.proveedores = proveedores;
        this.inventario = inventario;
    }

    public OrdenCompraService(
        OrdenCompraRepository ordenes,
        ProveedorRepository proveedores
    ) {
        this(ordenes, proveedores, null);
    }

    @Transactional(readOnly = true)
    public List<OrdenCompra> all() {
        return ordenes.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional(readOnly = true)
    public OrdenCompra byId(Long id) {
        return ordenes.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Orden de compra no encontrada"
            ));
    }

    @Transactional
    public OrdenCompra create(OrdenCompraRequest request) {
        String numero = limpiar(request.numero());

        if (ordenes.findByNumeroIgnoreCase(numero).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una orden con ese número"
            );
        }

        Proveedor proveedor = buscarProveedor(request.proveedorId());
        EstadoCompra estado = request.estado() == null
            ? EstadoCompra.PENDIENTE
            : request.estado();

        OrdenCompra orden = new OrdenCompra(numero, proveedor, estado);
        construirDetalles(request.detalles())
            .forEach(orden::agregarDetalle);

        return ordenes.saveAndFlush(orden);
    }

    @Transactional
    public OrdenCompra update(Long id, OrdenCompraRequest request) {
        OrdenCompra orden = byId(id);
        String numero = limpiar(request.numero());

        ordenes.findByNumeroIgnoreCase(numero).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El número de orden ya está asignado"
                );
            }
        });

        if (orden.getEstado() == EstadoCompra.RECIBIDA) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede editar una compra recibida"
            );
        }

        Proveedor proveedor = buscarProveedor(request.proveedorId());
        EstadoCompra estado = request.estado() == null
            ? orden.getEstado()
            : request.estado();

        orden.actualizar(
            numero,
            proveedor,
            estado,
            construirDetalles(request.detalles())
        );

        return ordenes.saveAndFlush(orden);
    }

    @Transactional
    public void delete(Long id) {
        OrdenCompra orden = byId(id);

        if (orden.getEstado() == EstadoCompra.RECIBIDA) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede eliminar una compra recibida"
            );
        }

        ordenes.delete(orden);
        ordenes.flush();
    }

    @Transactional
    public OrdenCompra recibir(Long id) {
        OrdenCompra orden = byId(id);
        if (orden.getEstado() == EstadoCompra.RECIBIDA) {
            return orden;
        }
        if (orden.getEstado() == EstadoCompra.ANULADA) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede recibir una orden anulada"
            );
        }

        java.util.Map<String, Integer> cantidades = new java.util.LinkedHashMap<>();
        orden.getDetalles().forEach(detalle -> cantidades.merge(
            limpiar(detalle.getCodigoProducto()).toUpperCase(java.util.Locale.ROOT),
            detalle.getCantidad(),
            Integer::sum
        ));
        try {
            for (var detalle : cantidades.entrySet()) {
                String codigo = detalle.getKey();
                String referencia = "COMPRA-OC-" + id + "-" + codigo;
                inventario.registrarMovimiento(
                    codigo,
                    "ENTRADA",
                    detalle.getValue(),
                    "Recepción orden " + orden.getNumero(),
                    referencia
                );
            }
        } catch (RuntimeException error) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "La recepción quedó parcial. Puede reintentarse sin duplicar entradas",
                error
            );
        }

        orden.marcarRecibida();
        return ordenes.saveAndFlush(orden);
    }

    private Proveedor buscarProveedor(Long proveedorId) {
        Proveedor proveedor = proveedores.findById(proveedorId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Proveedor no encontrado"
            ));

        if (!proveedor.isActivo()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El proveedor está inactivo"
            );
        }

        return proveedor;
    }

    private List<DetalleCompra> construirDetalles(
        List<DetalleCompraRequest> detalles
    ) {
        if (detalles == null || detalles.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La orden debe incluir al menos un producto"
            );
        }

        return detalles.stream()
            .map(detalle -> new DetalleCompra(
                limpiar(detalle.codigoProducto()),
                limpiar(detalle.descripcion()),
                detalle.cantidad(),
                detalle.costoUnitario()
            ))
            .toList();
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
