package cl.maderasfinas.catalogo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "productos",
    uniqueConstraints = @UniqueConstraint(columnNames = "codigo")
)
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 80)
    private String material;

    @Column(nullable = false)
    private int tiempo;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(precision = 12, scale = 2)
    private BigDecimal precioAnterior;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private int stockCritico;

    @Column(nullable = false, length = 200)
    private String imagen;

    protected Producto() {
    }

    public Producto(
        String codigo,
        String nombre,
        Categoria categoria,
        String material,
        int tiempo,
        BigDecimal precio,
        int stock,
        int stockCritico,
        String imagen
    ) {
        this(
            codigo,
            nombre,
            categoria,
            material,
            tiempo,
            precio,
            stock,
            stockCritico,
            imagen,
            null
        );
    }

    public Producto(
        String codigo,
        String nombre,
        Categoria categoria,
        String material,
        int tiempo,
        BigDecimal precio,
        int stock,
        int stockCritico,
        String imagen,
        BigDecimal precioAnterior
    ) {
        this.codigo = limpiar(codigo);
        this.nombre = limpiar(nombre);
        this.categoria = categoria;
        this.material = limpiar(material);
        this.tiempo = tiempo;
        this.precio = precio;
        this.stock = stock;
        this.stockCritico = stockCritico;
        this.imagen = limpiar(imagen);
        this.precioAnterior = precioAnterior;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getMaterial() {
        return material;
    }

    public int getTiempo() {
        return tiempo;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public BigDecimal getPrecioAnterior() {
        return precioAnterior;
    }

    public int getStock() {
        return stock;
    }

    public int getStockCritico() {
        return stockCritico;
    }

    public String getImagen() {
        return imagen;
    }

    public void actualizarStock(int stock) {
        this.stock = stock;
    }

    public void actualizar(
        Producto nuevo,
        Categoria nuevaCategoria
    ) {
        nombre = nuevo.nombre;
        categoria = nuevaCategoria;
        material = nuevo.material;
        tiempo = nuevo.tiempo;
        precio = nuevo.precio;
        stock = nuevo.stock;
        stockCritico = nuevo.stockCritico;
        imagen = nuevo.imagen;
        precioAnterior = nuevo.precioAnterior;
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
