package cl.maderasfinas.inventario.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "movimientos_inventario")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_producto", nullable = false, length = 20)
    private String codigoProducto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false)
    private int stockAnterior;

    @Column(nullable = false)
    private int stockPosterior;

    @Column(length = 250)
    private String motivo;

    @Column(length = 120, unique = true)
    private String referencia;

    @Column(nullable = false)
    private Instant fechaMovimiento;

    protected MovimientoInventario() {
    }

    public MovimientoInventario(
        String codigoProducto,
        TipoMovimiento tipo,
        int cantidad,
        int stockAnterior,
        int stockPosterior,
        String motivo
    ) {
        this(codigoProducto, tipo, cantidad, stockAnterior, stockPosterior, motivo, null);
    }

    public MovimientoInventario(
        String codigoProducto,
        TipoMovimiento tipo,
        int cantidad,
        int stockAnterior,
        int stockPosterior,
        String motivo,
        String referencia
    ) {
        this.codigoProducto = limpiar(codigoProducto);
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.stockAnterior = stockAnterior;
        this.stockPosterior = stockPosterior;
        this.motivo = limpiar(motivo);
        this.referencia = limpiar(referencia);
        this.fechaMovimiento = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getStockAnterior() {
        return stockAnterior;
    }

    public int getStockPosterior() {
        return stockPosterior;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getReferencia() {
        return referencia;
    }

    public Instant getFechaMovimiento() {
        return fechaMovimiento;
    }

    public void actualizar(
        TipoMovimiento tipo,
        int cantidad,
        int stockAnterior,
        int stockPosterior,
        String motivo
    ) {
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.stockAnterior = stockAnterior;
        this.stockPosterior = stockPosterior;
        this.motivo = limpiar(motivo);
        this.fechaMovimiento = Instant.now();
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
