package cl.maderasfinas.compras.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "proveedores",
    uniqueConstraints = @UniqueConstraint(columnNames = "rut")
)
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String rut;

    @Column(nullable = false, length = 120)
    private String razonSocial;

    @Column(length = 100)
    private String contacto;

    @Column(length = 120)
    private String correo;

    @Column(length = 20)
    private String telefono;

    @Column(length = 300)
    private String direccion;

    @Column(nullable = false)
    private boolean activo = true;

    protected Proveedor() {
    }

    public Proveedor(
        String rut,
        String razonSocial,
        String contacto,
        String correo,
        String telefono,
        String direccion,
        boolean activo
    ) {
        this.rut = limpiar(rut).toUpperCase();
        this.razonSocial = limpiar(razonSocial);
        this.contacto = limpiar(contacto);
        this.correo = limpiar(correo);
        this.telefono = limpiar(telefono);
        this.direccion = limpiar(direccion);
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public String getRut() {
        return rut;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getContacto() {
        return contacto;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void actualizar(
        String rut,
        String razonSocial,
        String contacto,
        String correo,
        String telefono,
        String direccion,
        boolean activo
    ) {
        this.rut = limpiar(rut).toUpperCase();
        this.razonSocial = limpiar(razonSocial);
        this.contacto = limpiar(contacto);
        this.correo = limpiar(correo);
        this.telefono = limpiar(telefono);
        this.direccion = limpiar(direccion);
        this.activo = activo;
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}