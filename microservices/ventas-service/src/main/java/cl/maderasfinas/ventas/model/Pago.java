package cl.maderasfinas.ventas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venta_id", nullable = false, unique = true)
    private Venta venta;

    @Column(nullable = false, length = 30)
    private String estado = "APROBADO";

    @Column(nullable = false, length = 40)
    private String metodo = "SIMULADO";

    @Column(length = 160)
    private String referencia;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false)
    private Instant creadoEn = Instant.now();

    protected Pago() {
    }

    public Pago(BigDecimal monto) {
        this("APROBADO", "SIMULADO", monto);
    }

    public Pago(String estado, String metodo, BigDecimal monto) {
        this(estado, metodo, monto, null);
    }

    public Pago(String estado, String metodo, BigDecimal monto, String referencia) {
        this.estado = estado;
        this.metodo = metodo;
        this.monto = monto;
        this.referencia = referencia;
    }

    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    public Long getId() {
        return id;
    }

    public String getEstado() {
        return estado;
    }

    public String getMetodo() {
        return metodo;
    }

    public String getReferencia() {
        return referencia;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
