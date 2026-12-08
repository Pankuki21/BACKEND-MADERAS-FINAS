package cl.maderasfinas.inventario.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "inventarios",
    uniqueConstraints = @UniqueConstraint(
        columnNames = "codigo_producto"
    )
)
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_producto", nullable = false, length = 20)
    private String codigoProducto;

    @Column(nullable = false)
    private int stockActual;

    @Column(nullable = false)
    private int stockCritico;

    @Column(nullable = false)
    private Instant actualizadoEn;

    protected Inventario() {
    }

    public Inventario(
        String codigoProducto,
        int stockActual,
        int stockCritico
    ) {
        this.codigoProducto = limpiar(codigoProducto);
        this.stockActual = stockActual;
        this.stockCritico = stockCritico;
        this.actualizadoEn = Instant.now();
    }

    @PrePersist
    @PreUpdate
    void actualizarFecha() {
        actualizadoEn = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public int getStockActual() {
        return stockActual;
    }

    public int getStockCritico() {
        return stockCritico;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }

    public void actualizar(int stockActual, int stockCritico) {
        this.stockActual = stockActual;
        this.stockCritico = stockCritico;
        this.actualizadoEn = Instant.now();
    }

    public void actualizarStock(int stockActual) {
        this.stockActual = stockActual;
        this.actualizadoEn = Instant.now();
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}