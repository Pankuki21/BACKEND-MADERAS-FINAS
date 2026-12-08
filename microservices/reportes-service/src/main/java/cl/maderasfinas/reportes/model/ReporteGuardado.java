package cl.maderasfinas.reportes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "reportes_guardados")
public class ReporteGuardado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private LocalDate desde;

    @Column(nullable = false)
    private LocalDate hasta;

    @Lob
    @Column(nullable = false)
    private String contenidoJson;

    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();

    @Column(nullable = false)
    private Instant actualizadoEn = Instant.now();

    protected ReporteGuardado() {
    }

    public ReporteGuardado(
        String nombre,
        String descripcion,
        LocalDate desde,
        LocalDate hasta,
        String contenidoJson
    ) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.desde = desde;
        this.hasta = hasta;
        this.contenidoJson = contenidoJson;
    }

    public void actualizar(
        String nombre,
        String descripcion
    ) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.actualizadoEn = Instant.now();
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

    public LocalDate getDesde() {
        return desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public String getContenidoJson() {
        return contenidoJson;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }
}