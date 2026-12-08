package cl.maderasfinas.catalogo.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "categorias",
    uniqueConstraints = @UniqueConstraint(columnNames = "nombre")
)
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(length = 250)
    private String descripcion;

    @Column(nullable = false)
    private boolean activa = true;

    protected Categoria() {
    }

    public Categoria(String nombre, String descripcion, boolean activa) {
        this.nombre = limpiar(nombre);
        this.descripcion = limpiar(descripcion);
        this.activa = activa;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isActiva() {
        return activa;
    }

    public void actualizar(
        String nombre,
        String descripcion,
        boolean activa
    ) {
        this.nombre = limpiar(nombre);
        this.descripcion = limpiar(descripcion);
        this.activa = activa;
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}