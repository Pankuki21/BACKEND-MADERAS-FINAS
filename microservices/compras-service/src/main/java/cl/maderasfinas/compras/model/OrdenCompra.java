package cl.maderasfinas.compras.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "ordenes_compra",
    uniqueConstraints = @UniqueConstraint(columnNames = "numero")
)
public class OrdenCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String numero;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCompra estado = EstadoCompra.PENDIENTE;

    @Column(nullable = false)
    private Instant fechaCreacion = Instant.now();

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(
        mappedBy = "ordenCompra",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
    private List<DetalleCompra> detalles = new ArrayList<>();

    protected OrdenCompra() {
    }

    public OrdenCompra(
        String numero,
        Proveedor proveedor,
        EstadoCompra estado
    ) {
        this.numero = limpiar(numero);
        this.proveedor = proveedor;
        this.estado = estado == null
            ? EstadoCompra.PENDIENTE
            : estado;
        this.fechaCreacion = Instant.now();
        this.total = BigDecimal.ZERO;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public EstadoCompra getEstado() {
        return estado;
    }

    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<DetalleCompra> getDetalles() {
        return detalles;
    }

    public void actualizar(
        String numero,
        Proveedor proveedor,
        EstadoCompra estado,
        List<DetalleCompra> nuevosDetalles
    ) {
        this.numero = limpiar(numero);
        this.proveedor = proveedor;
        this.estado = estado == null
            ? EstadoCompra.PENDIENTE
            : estado;

        this.detalles.clear();

        for (DetalleCompra detalle : nuevosDetalles) {
            agregarDetalle(detalle);
        }

        recalcularTotal();
    }

    public void agregarDetalle(DetalleCompra detalle) {
        detalle.asignarOrden(this);
        detalles.add(detalle);
        recalcularTotal();
    }

    public void marcarRecibida() {
        estado = EstadoCompra.RECIBIDA;
    }

    private void recalcularTotal() {
        total = detalles.stream()
            .map(DetalleCompra::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
