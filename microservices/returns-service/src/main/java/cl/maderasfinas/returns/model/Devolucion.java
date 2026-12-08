package cl.maderasfinas.returns.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "devoluciones",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_devolucion_idempotencia",
        columnNames = "clave_idempotencia"
    )
)
public class Devolucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "venta_id", nullable = false, length = 24)
    private String ventaId;

    @Column(nullable = false, length = 100)
    private String cliente;

    @Column(nullable = false, length = 500)
    private String motivo;

    @Column(nullable = false, length = 20)
    private String estado = "Procesada";

    @Column(name = "tipo_devolucion", nullable = false, length = 20)
    private String tipoDevolucion;

    @Column(name = "registrado_por", nullable = false, length = 120)
    private String registradoPor;

    @Column(name = "clave_idempotencia", nullable = false, length = 64)
    private String claveIdempotencia;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private Instant fechaRegistro = Instant.now();

    @Column(name = "monto_devolucion", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoDevolucion = BigDecimal.ZERO;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "devolucion_detalles",
        joinColumns = @JoinColumn(name = "devolucion_id")
    )
    @OrderColumn(name = "posicion")
    private List<Linea> articulos = new ArrayList<>();

    protected Devolucion() {
    }

    public Devolucion(
        String ventaId,
        String cliente,
        String motivo,
        String tipoDevolucion,
        String registradoPor,
        String claveIdempotencia,
        BigDecimal montoDevolucion
    ) {
        this.ventaId = ventaId;
        this.cliente = cliente;
        this.motivo = motivo;
        this.tipoDevolucion = tipoDevolucion;
        this.registradoPor = registradoPor;
        this.claveIdempotencia = claveIdempotencia;
        this.montoDevolucion = montoDevolucion;
    }

    public void agregarArticulo(Linea linea) {
        articulos.add(linea);
    }

    public Long getId() {
        return id;
    }

    public String getVentaId() {
        return ventaId;
    }

    public String getCliente() {
        return cliente;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getEstado() {
        return estado;
    }

    public String getTipoDevolucion() {
        return tipoDevolucion;
    }

    public String getRegistradoPor() {
        return registradoPor;
    }

    public Instant getFechaRegistro() {
        return fechaRegistro;
    }

    public BigDecimal getMontoDevolucion() {
        return montoDevolucion;
    }

    public List<Linea> getArticulos() {
        return articulos;
    }

    @Embeddable
    public static class Linea {

        @Column(name = "codigo_producto", nullable = false, length = 20)
        private String codigo;

        @Column(name = "nombre_producto", nullable = false, length = 100)
        private String nombre;

        @Column(name = "cantidad_comprada", nullable = false)
        private int cantidadComprada;

        @Column(name = "cantidad_devuelta", nullable = false)
        private int cantidadDevuelta;

        @Column(name = "precio_unitario", nullable = false, precision = 12, scale = 2)
        private BigDecimal precioUnitario;

        @Column(nullable = false)
        private boolean stockRepuesto;

        protected Linea() {
        }

        public Linea(
            String codigo,
            String nombre,
            int cantidadComprada,
            int cantidadDevuelta,
            BigDecimal precioUnitario,
            boolean stockRepuesto
        ) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.cantidadComprada = cantidadComprada;
            this.cantidadDevuelta = cantidadDevuelta;
            this.precioUnitario = precioUnitario;
            this.stockRepuesto = stockRepuesto;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getNombre() {
            return nombre;
        }

        public int getCantidadComprada() {
            return cantidadComprada;
        }

        public int getCantidadDevuelta() {
            return cantidadDevuelta;
        }

        public BigDecimal getPrecioUnitario() {
            return precioUnitario;
        }

        public BigDecimal getSubtotal() {
            return precioUnitario.multiply(
                BigDecimal.valueOf(cantidadDevuelta)
            );
        }

        public boolean isStockRepuesto() {
            return stockRepuesto;
        }
    }
}