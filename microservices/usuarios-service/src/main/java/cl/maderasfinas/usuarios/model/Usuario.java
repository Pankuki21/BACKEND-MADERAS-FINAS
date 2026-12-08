package cl.maderasfinas.usuarios.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "usuarios",
    uniqueConstraints = @UniqueConstraint(columnNames = "email")
)
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20)
    private String run;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(length = 20)
    private String telefono;

    @Column(length = 60)
    private String region;

    @Column(length = 60)
    private String comuna;

    @Column(length = 300)
    private String direccion;

    @Column(nullable = false)
    private boolean activo = true;

    protected Usuario() {
    }

    public Usuario(
        String run,
        String nombre,
        String apellidos,
        String email,
        String passwordHash,
        Rol rol,
        String telefono,
        String region,
        String comuna,
        String direccion
    ) {
        this.run = limpiar(run);
        this.nombre = limpiar(nombre);
        this.apellidos = limpiar(apellidos);
        this.email = normalizarEmail(email);
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.telefono = limpiar(telefono);
        this.region = limpiar(region);
        this.comuna = limpiar(comuna);
        this.direccion = limpiar(direccion);
    }

    public Long getId() {
        return id;
    }

    public String getRun() {
        return run;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Rol getRol() {
        return rol;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getRegion() {
        return region;
    }

    public String getComuna() {
        return comuna;
    }

    public String getDireccion() {
        return direccion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void actualizar(
        String run,
        String nombre,
        String apellidos,
        String email,
        Rol rol,
        String telefono,
        String region,
        String comuna,
        String direccion
    ) {
        this.run = limpiar(run);
        this.nombre = limpiar(nombre);
        this.apellidos = limpiar(apellidos);
        this.email = normalizarEmail(email);
        this.rol = rol;
        this.telefono = limpiar(telefono);
        this.region = limpiar(region);
        this.comuna = limpiar(comuna);
        this.direccion = limpiar(direccion);
    }

    public void actualizarPassword(String nuevoHash) {
        if (nuevoHash != null && !nuevoHash.isBlank()) {
            this.passwordHash = nuevoHash;
        }
    }

    public void activar() {
        this.activo = true;
    }

    private static String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }

    private static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
