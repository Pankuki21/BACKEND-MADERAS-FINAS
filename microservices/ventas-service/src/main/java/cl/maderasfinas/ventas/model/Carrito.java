package cl.maderasfinas.ventas.model;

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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "carritos",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_carrito_email",
        columnNames = "email"
    )
)
public class Carrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String email;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "carrito_articulos",
        joinColumns = @JoinColumn(name = "carrito_id")
    )
    private List<Linea> articulos = new ArrayList<>();

    @Column(nullable = false)
    private Instant actualizadoEn = Instant.now();

    protected Carrito() {
    }

    public Carrito(String email) {
        this.email = email;
    }

    public void reemplazarArticulos(List<Linea> articulos) {
        this.articulos.clear();
        this.articulos.addAll(articulos);
        this.actualizadoEn = Instant.now();
    }

    public void agregarOActualizar(Linea nueva) {
        articulos.removeIf(
            linea -> linea.getCodigo().equalsIgnoreCase(nueva.getCodigo())
        );
        articulos.add(nueva);
        actualizadoEn = Instant.now();
    }

    public void quitar(String codigo) {
        articulos.removeIf(
            linea -> linea.getCodigo().equalsIgnoreCase(codigo)
        );
        actualizadoEn = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public List<Linea> getArticulos() {
        return articulos;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }

    @Embeddable
    public static class Linea {

        @Column(name = "codigo_producto", nullable = false, length = 20)
        private String codigo;

        @Column(name = "nombre_producto", nullable = false, length = 100)
        private String nombre;

        @Column(nullable = false, precision = 12, scale = 2)
        private BigDecimal precio;

        @Column(length = 200)
        private String imagen;

        @Column(nullable = false)
        private int cantidad;

        protected Linea() {
        }

        public Linea(
            String codigo,
            String nombre,
            BigDecimal precio,
            String imagen,
            int cantidad
        ) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.precio = precio;
            this.imagen = imagen;
            this.cantidad = cantidad;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getNombre() {
            return nombre;
        }

        public BigDecimal getPrecio() {
            return precio;
        }

        public String getImagen() {
            return imagen;
        }

        public int getCantidad() {
            return cantidad;
        }
    }
}