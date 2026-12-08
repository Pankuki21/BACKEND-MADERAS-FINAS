package cl.maderasfinas.backend.service;

import cl.maderasfinas.backend.dto.ApiDtos.OrderRequest;
import cl.maderasfinas.backend.model.OrderLine;
import cl.maderasfinas.backend.model.Product;
import cl.maderasfinas.backend.model.PurchaseOrder;
import cl.maderasfinas.backend.repository.OrderRepository;
import cl.maderasfinas.backend.repository.ProductRepository;
import cl.maderasfinas.backend.repository.ProductReturnRepository;
import cl.maderasfinas.backend.dto.ApiDtos.OrderItemRequest;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Locale;

@Service
public class OrderService {

    private final OrderRepository orders;

    private final ProductRepository products;

    private final ProductReturnRepository returns;

    public OrderService(

        OrderRepository orders,
        ProductRepository products,
        ProductReturnRepository returns

    ) {

        this.orders = orders;
        this.products = products;
        this.returns = returns;

    }

    // ESTADOS PERMITIDOS

    private static final List<String> ESTADOS =
        List.of(
            "Pendiente",
            "En preparación",
            "Despachado",
            "Entregado",
            "Anulado"
        );

    // CONSULTAR TODOS LOS PEDIDOS

    @Transactional(readOnly = true)
    public List<PurchaseOrder> all() {

        return orders.findAll();

    }

    // REGISTRAR UNA VENTA

    @Transactional
    public PurchaseOrder create(
        OrderRequest solicitud
    ) {

        validarSolicitud(solicitud);

        Map<String, Integer> cantidades =
            agruparProductos(solicitud.articulos());

        PurchaseOrder pedido = new PurchaseOrder(

            solicitud.cliente().trim(),

            solicitud.email().trim(),

            solicitud.telefono()

        );

        for (
            Map.Entry<String, Integer> entrada
            : cantidades.entrySet()
        ) {

            String codigo = entrada.getKey();

            int cantidad = entrada.getValue();

            Product producto =
                products.findByCodigoForUpdate(codigo)

                    .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Producto no encontrado: " + codigo
                        )
                    );

            try {

                producto.reduceStock(cantidad);

            } catch (IllegalArgumentException error) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    error.getMessage()
                );

            }

            OrderLine detalle = new OrderLine(

                producto,
                cantidad

            );

            pedido.addLine(detalle);

        }

        return orders.saveAndFlush(pedido);

    }

    // VALIDAR SOLICITUD

    private void validarSolicitud(
        OrderRequest solicitud
    ) {

        if (solicitud == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La solicitud es obligatoria"
            );

        }

        if (
            solicitud.cliente() == null ||
            solicitud.cliente().isBlank() ||
            solicitud.cliente().trim().length() > 100
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El nombre del cliente es invalido"
            );

        }

        if (
            solicitud.email() == null ||
            solicitud.email().isBlank() ||
            solicitud.email().trim().length() > 120
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El correo del cliente es invalido"
            );

        }

        if (
            solicitud.telefono() != null &&
            solicitud.telefono().length() > 20
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El telefono es invalido"
            );

        }

        if (
            solicitud.articulos() == null ||
            solicitud.articulos().isEmpty()
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Agregue al menos un producto"
            );

        }

        if (solicitud.articulos().size() > 100) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El pedido admite hasta 100 lineas"
            );

        }

    }

    // AGRUPAR PRODUCTOS REPETIDOS

    private Map<String, Integer> agruparProductos(

        List<OrderItemRequest> articulos

    ) {

        Map<String, Integer> cantidades =
            new TreeMap<>();

        for (OrderItemRequest articulo : articulos) {

            if (
                articulo == null ||
                articulo.codigo() == null ||
                articulo.codigo().isBlank() ||
                articulo.codigo().trim().length() > 20 ||
                articulo.cantidad() < 1
            ) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Codigo o cantidad de producto invalida"
                );

            }

            String codigo = articulo.codigo()

                .trim()

                .toUpperCase(Locale.ROOT);

            try {

                cantidades.merge(

                    codigo,

                    articulo.cantidad(),

                    Math::addExact

                );

            } catch (ArithmeticException error) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad supera el limite permitido"
                );

            }

        }

        return cantidades;

    }

    // ACTUALIZAR ESTADO DEL PEDIDO

    @Transactional
    public PurchaseOrder status(
        Long id,
        String estado
    ) {

        if (
            estado == null ||
            !ESTADOS.contains(estado)
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Estado invalido"
            );

        }

        PurchaseOrder pedido =
            orders.findByIdForUpdate(id)

                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido no encontrado"
                    )
                );

        if (
            !estado.equals(pedido.getEstado()) &&
            returns.countByPedido_Id(id) > 0
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede modificar el estado de un pedido con devoluciones registradas"
            );

        }

        pedido.setEstado(estado);

        for (OrderLine articulo : pedido.getArticulos()) {

            articulo.getProducto().getCodigo();

        }

        return orders.saveAndFlush(pedido);
    }
}
