package cl.maderasfinas.returns.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(
    name = "despachos",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_despacho_venta",
        columnNames = "venta_id"
    )
)
public class Despacho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "venta_id", nullable = false, length = 24)
    private String ventaId;

    @Column(nullable = false, length = 100)
    private String cliente;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(nullable = false, length = 180)
    private String direccion;

    @Column(length = 50)
    private String piso;

    @Column(nullable = false, length = 80)
    private String region;

    @Column(nullable = false, length = 80)
    private String comuna;

    @Column(length = 250)
    private String indicaciones;

    @Column(length = 80)
    private String transportista;

    @Column(name = "codigo_seguimiento", length = 80)
    private String codigoSeguimiento;

    @Column(nullable = false, length = 30)
    private String estado = "Preparando";

    @Column(length = 250)
    private String observacion;

    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();

    @Column(nullable = false)
    private Instant actualizadoEn = Instant.now();

    protected Despacho() {
    }

    public Despacho(
        String ventaId,
        String cliente,
        String email,
        String direccion,
        String piso,
        String region,
        String comuna,
        String indicaciones,
        String transportista,
        String codigoSeguimiento
    ) {
        this.ventaId = ventaId;
        this.cliente = cliente;
        this.email = email;
        this.direccion = direccion;
        this.piso = piso;
        this.region = region;
        this.comuna = comuna;
        this.indicaciones = indicaciones;
        this.transportista = transportista;
        this.codigoSeguimiento = codigoSeguimiento;
    }

    public void actualizar(
        String estado,
        String transportista,
        String codigoSeguimiento,
        String observacion
    ) {
        this.estado = estado;
        this.transportista = transportista;
        this.codigoSeguimiento = codigoSeguimiento;
        this.observacion = observacion;
        this.actualizadoEn = Instant.now();
    }

    public Long getId() { return id; }
    public String getVentaId() { return ventaId; }
    public String getCliente() { return cliente; }
    public String getEmail() { return email; }
    public String getDireccion() { return direccion; }
    public String getPiso() { return piso; }
    public String getRegion() { return region; }
    public String getComuna() { return comuna; }
    public String getIndicaciones() { return indicaciones; }
    public String getTransportista() { return transportista; }
    public String getCodigoSeguimiento() { return codigoSeguimiento; }
    public String getEstado() { return estado; }
    public String getObservacion() { return observacion; }
    public Instant getCreadoEn() { return creadoEn; }
    public Instant getActualizadoEn() { return actualizadoEn; }
}
