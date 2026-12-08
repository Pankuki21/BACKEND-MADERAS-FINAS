package cl.maderasfinas.backend.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(
    name = "devoluciones",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = "clave_idempotencia"
        )
    },
    indexes = {
        @Index(
            name = "idx_devolucion_pedido",
            columnList = "pedido_id"
        ),
        @Index(
            name = "idx_devolucion_fecha",
            columnList = "fecha_registro"
        )
    }
)
public class ProductReturn {

    @Id
    @GeneratedValue(
        strategy = GenerationType.IDENTITY
    )
    private Long id;

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "pedido_id",
        nullable = false
    )
    private PurchaseOrder pedido;

    @Column(
        nullable = false,
        length = 100
    )
    private String cliente;

    @Column(
        nullable = false,
        length = 500
    )
    private String motivo;

    @Column(
        nullable = false,
        length = 20
    )
    private String estado = "Procesada";

    @Column(
        name = "tipo_devolucion",
        nullable = false,
        length = 20
    )
    private String tipoDevolucion;

    @Column(
        name = "registrado_por",
        nullable = false,
        length = 120
    )
    private String registradoPor;

    @Column(
        name = "fecha_registro",
        nullable = false,
        updatable = false
    )
    private Instant fechaRegistro = Instant.now();

    @Column(
        name = "clave_idempotencia",
        nullable = false,
        updatable = false,
        length = 64
    )
    private String claveIdempotencia;

    @Column(
        name = "huella_solicitud",
        nullable = false,
        updatable = false,
        length = 64
    )
    private String huellaSolicitud;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
        name = "devolucion_detalles",
        joinColumns = @JoinColumn(
            name = "devolucion_id"
        )
    )
    @OrderColumn(name = "posicion")
    private List<ReturnLine> articulos =
        new ArrayList<>();

    protected ProductReturn() {}

    public ProductReturn(

        PurchaseOrder pedido,
        String motivo,
        String tipoDevolucion,
        String registradoPor,
        String claveIdempotencia,
        String huellaSolicitud

    ) {

        this.pedido = Objects.requireNonNull(pedido);

        this.cliente = pedido.getCliente();

        this.motivo = Objects.requireNonNull(motivo);

        this.tipoDevolucion =
            Objects.requireNonNull(tipoDevolucion);

        this.registradoPor =
            Objects.requireNonNull(registradoPor);

        this.claveIdempotencia =
            Objects.requireNonNull(claveIdempotencia);

        this.huellaSolicitud =
            Objects.requireNonNull(huellaSolicitud);

        if (!List.of("Total", "Parcial")
            .contains(tipoDevolucion)) {

            throw new IllegalArgumentException(
                "Tipo de devolucion invalido"
            );

        }

    }

    public void agregarArticulo(ReturnLine articulo) {

        articulos.add(
            Objects.requireNonNull(articulo)
        );

    }

    public Long getId() {
        return id;
    }

    public PurchaseOrder getPedido() {
        return pedido;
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

    public String getClaveIdempotencia() {
        return claveIdempotencia;
    }

    public String getHuellaSolicitud() {
        return huellaSolicitud;
    }

    public List<ReturnLine> getArticulos() {
        return List.copyOf(articulos);
    }

    public long getTotalUnidades() {

        return articulos.stream()

            .mapToLong(
                ReturnLine::getCantidadDevuelta
            )

            .sum();

    }

    public long getUnidadesRepuestas() {

        return articulos.stream()

            .filter(
                ReturnLine::isStockRepuesto
            )

            .mapToLong(
                ReturnLine::getCantidadDevuelta
            )

            .sum();

    }

    public BigDecimal getMontoDevolucion() {

        return articulos.stream()

            .map(ReturnLine::getSubtotal)

            .reduce(
                BigDecimal.ZERO,
                BigDecimal::add
            );

    }

    @Embeddable
    public static class ReturnLine {

        @Column(
            nullable = false,
            length = 20
        )
        private String codigo;

        @Column(
            nullable = false,
            length = 100
        )
        private String nombre;

        @Column(
            name = "cantidad_comprada",
            nullable = false
        )
        private int cantidadComprada;

        @Column(
            name = "cantidad_devuelta",
            nullable = false
        )
        private int cantidadDevuelta;

        @Column(
            name = "precio_unitario",
            nullable = false,
            precision = 12,
            scale = 2
        )
        private BigDecimal precioUnitario;

        @Column(
            name = "stock_repuesto",
            nullable = false
        )
        private boolean stockRepuesto;

        protected ReturnLine() {}

        public ReturnLine(

            String codigo,
            String nombre,
            int cantidadComprada,
            int cantidadDevuelta,
            BigDecimal precioUnitario,
            boolean stockRepuesto

        ) {

            if (cantidadComprada < 1 ||
                cantidadDevuelta < 1 ||
                cantidadDevuelta > cantidadComprada) {

                throw new IllegalArgumentException(
                    "Cantidad de devolucion invalida"
                );

            }

            if (precioUnitario == null ||
                precioUnitario.signum() < 0) {

                throw new IllegalArgumentException(
                    "Precio unitario invalido"
                );

            }

            this.codigo =
                Objects.requireNonNull(codigo);

            this.nombre =
                Objects.requireNonNull(nombre);

            this.cantidadComprada =
                cantidadComprada;

            this.cantidadDevuelta =
                cantidadDevuelta;

            this.precioUnitario =
                precioUnitario;

            this.stockRepuesto =
                stockRepuesto;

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

        public boolean isStockRepuesto() {
            return stockRepuesto;
        }

        public BigDecimal getSubtotal() {

            return precioUnitario.multiply(

                BigDecimal.valueOf(
                    cantidadDevuelta
                )
            );
        }
    }
}
