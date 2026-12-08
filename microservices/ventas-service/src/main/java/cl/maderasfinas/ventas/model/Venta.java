package cl.maderasfinas.ventas.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String cliente;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(length = 20)
    private String telefono;

    @Column(length = 150)
    private String direccion;

    @Column(length = 50)
    private String piso;

    @Column(length = 80)
    private String region;

    @Column(length = 80)
    private String comuna;

    @Column(length = 300)
    private String indicaciones;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false, length = 30)
    private String estado = "Pendiente";

    @Column(nullable = false)
    private Instant creadoEn = Instant.now();

    @OneToMany(
        mappedBy = "venta",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
    private List<DetalleVenta> articulos = new ArrayList<>();

    @OneToOne(mappedBy = "venta", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Pago pago;

    protected Venta() {
    }

    public Venta(
        String cliente,
        String email,
        String telefono,
        String direccion,
        String piso,
        String region,
        String comuna,
        String indicaciones
    ) {
        this.cliente = cliente;
        this.email = email;
        this.telefono = telefono;
        this.direccion = direccion;
        this.piso = piso;
        this.region = region;
        this.comuna = comuna;
        this.indicaciones = indicaciones;
    }

    public void agregarArticulo(DetalleVenta detalle) {
        detalle.setVenta(this);
        articulos.add(detalle);
        total = total.add(
            detalle.getPrecioUnitario()
                .multiply(BigDecimal.valueOf(detalle.getCantidad()))
        );
    }

    public void asignarPago(Pago pago) {
        this.pago = pago;
        pago.setVenta(this);
    }

    public Long getId() {
        return id;
    }

    public String getCliente() {
        return cliente;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() { return direccion; }
    public String getPiso() { return piso; }
    public String getRegion() { return region; }
    public String getComuna() { return comuna; }
    public String getIndicaciones() { return indicaciones; }

    public BigDecimal getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public List<DetalleVenta> getArticulos() {
        return articulos;
    }

    public Pago getPago() {
        return pago;
    }
}
