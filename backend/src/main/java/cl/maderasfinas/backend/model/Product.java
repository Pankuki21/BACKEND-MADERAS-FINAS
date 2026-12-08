package cl.maderasfinas.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Entity
@Table(
    name = "productos",
    uniqueConstraints = @UniqueConstraint(
        columnNames = "codigo"
    )
)
public class Product {

    @Id
    @GeneratedValue(
        strategy = GenerationType.IDENTITY
    )
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 20)
    private String codigo;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String categoria;

    @NotBlank
    @Column(nullable = false, length = 80)
    private String material;

    @Min(1)
    @Column(nullable = false)
    private int tiempo;

    @NotNull
    @DecimalMin("0.0")
    @Column(
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal precio;

    @Min(0)
    @Column(nullable = false)
    private int stock;

    @Min(0)
    @Column(nullable = false)
    private int stockCritico;

    @NotBlank
    @Column(nullable = false, length = 200)
    private String imagen;

    protected Product() {}

    public Product(

        String codigo,
        String nombre,
        String categoria,
        String material,
        int tiempo,
        BigDecimal precio,
        int stock,
        int stockCritico,
        String imagen
     
    ) {

        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.material = material;
        this.tiempo = tiempo;
        this.precio = precio;
        this.stock = stock;
        this.stockCritico = stockCritico;
        this.imagen = imagen;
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

    public String getCategoria() {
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

    public int getStock() {
        return stock;
    }

    public int getStockCritico() {
        return stockCritico;
    }

    public String getImagen() {
        return imagen;
    }

    public void updateFrom(Product producto) {

        codigo = producto.codigo;
        nombre = producto.nombre;
        categoria = producto.categoria;
        material = producto.material;
        tiempo = producto.tiempo;
        precio = producto.precio;
        stock = producto.stock;
        stockCritico = producto.stockCritico;
        imagen = producto.imagen;
    }

    public void reduceStock(int cantidad) {

        if (cantidad < 1) {

            throw new IllegalArgumentException(
                "La cantidad debe ser mayor que cero"
            );
        }

        if (stock < cantidad) {

            throw new IllegalArgumentException(
                "Stock insuficiente para " + codigo
            );
        }

        stock -= cantidad;
    }

    public void restoreStock(int cantidad) {

        if (cantidad < 1) {

            throw new IllegalArgumentException(
                "La cantidad a reponer debe ser mayor que cero"
            );
        }

        if (cantidad > Integer.MAX_VALUE - stock) {

            throw new IllegalArgumentException(
                "La reposicion supera el limite de inventario"
            );
        }

        stock += cantidad;
    }
}
