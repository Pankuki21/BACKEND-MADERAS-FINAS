package cl.maderasfinas.compras.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "detalles_compra")
public class DetalleCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orden_compra_id", nullable = false)
    private OrdenCompra ordenCompra;

    @Column(nullable = false, length = 20)
    private String codigoProducto;

    @Column(nullable = false, length = 120)
    private String descripcion;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costoUnitario;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    protected DetalleCompra() {
    }

    public DetalleCompra(
        String codigoProducto,
        String descripcion,
        int cantidad,
        BigDecimal costoUnitario
    ) {
        this.codigoProducto = limpiar(codigoProducto);
        this.descripcion = limpiar(descripcion);
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario.setScale(
            2,
            RoundingMode.HALF_UP
        );
        recalcularSubtotal();
    }

    public Long getId() {
        return id;
    }

    public OrdenCompra getOrdenCompra() {
        return ordenCompra;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getCostoUnitario() {
        return costoUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    void asignarOrden(OrdenCompra ordenCompra) {
        this.ordenCompra = ordenCompra;
    }

    private void recalcularSubtotal() {
        subtotal = costoUnitario
            .multiply(BigDecimal.valueOf(cantidad))
            .setScale(2, RoundingMode.HALF_UP);
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}