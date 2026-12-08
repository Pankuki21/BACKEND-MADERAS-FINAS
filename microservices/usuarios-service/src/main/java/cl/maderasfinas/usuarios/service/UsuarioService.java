package cl.maderasfinas.usuarios.service;

import cl.maderasfinas.usuarios.dto.UsuarioRequest;
import cl.maderasfinas.usuarios.model.Rol;
import cl.maderasfinas.usuarios.model.Usuario;
import cl.maderasfinas.usuarios.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
        UsuarioRepository usuarios,
        PasswordEncoder passwordEncoder
    ) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> all() {
        return usuarios.findAll();
    }

    public Usuario byId(Long id) {
        return usuarios.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));
    }

    @Transactional
    public Usuario create(UsuarioRequest request) {
        validarDatos(request);
        validarPassword(request.password());

        String email = normalizarEmail(request.email());

        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo ya está registrado"
            );
        }

        Usuario usuario = new Usuario(
            normalizarRun(request.run()),
            limpiar(request.nombre()),
            limpiar(request.apellidos()),
            email,
            passwordEncoder.encode(request.password()),
            rol(request.tipo()),
            limpiar(request.telefono()),
            limpiar(request.region()),
            limpiar(request.comuna()),
            limpiar(request.direccion())
        );

        return usuarios.save(usuario);
    }

    @Transactional
    public Usuario update(Long id, UsuarioRequest request) {
        Usuario usuario = byId(id);
        validarDatos(request);

        String email = normalizarEmail(request.email());
        Rol nuevoRol = rol(request.tipo());

        usuarios.findByEmailIgnoreCase(email).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo pertenece a otro usuario"
                );
            }
        });

        if (
            esUsuarioActual(usuario)
            && (
                !usuario.getEmail().equalsIgnoreCase(email)
                || usuario.getRol() != nuevoRol
            )
        ) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No puedes modificar tu propio correo o rol"
            );
        }

        if (usuario.getRol() == Rol.ADMIN && nuevoRol != Rol.ADMIN) {
            protegerUltimoAdministrador(usuario);
        }

        usuario.actualizar(
            normalizarRun(request.run()),
            limpiar(request.nombre()),
            limpiar(request.apellidos()),
            email,
            nuevoRol,
            limpiar(request.telefono()),
            limpiar(request.region()),
            limpiar(request.comuna()),
            limpiar(request.direccion())
        );

        if (request.password() != null && !request.password().isBlank()) {
            validarPassword(request.password());
            usuario.actualizarPassword(
                passwordEncoder.encode(request.password())
            );
        }

        return usuarios.save(usuario);
    }

    @Transactional
    public void delete(Long id) {
        Usuario usuario = byId(id);

        if (esUsuarioActual(usuario)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No puedes eliminar tu propia cuenta"
            );
        }

        protegerUltimoAdministrador(usuario);
        usuarios.delete(usuario);
    }

    private void validarDatos(UsuarioRequest request) {
        if (request == null) {
            error("Los datos del usuario son obligatorios");
        }

        if (!runValido(request.run())) {
            error("El RUN ingresado no es válido");
        }

        validarTexto(request.nombre(), 50, "Nombre");
        validarTexto(request.apellidos(), 100, "Apellidos");
        validarTexto(request.region(), 60, "Región");
        validarTexto(request.comuna(), 60, "Comuna");
        validarTexto(request.direccion(), 300, "Dirección");

        String email = normalizarEmail(request.email());
        if (
            email.length() > 120
            || !email.matches(
                "^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$"
            )
        ) {
            error(
                "El correo debe terminar en @duoc.cl, "
                    + "@profesor.duoc.cl o @gmail.com"
            );
        }

        String telefono = limpiar(request.telefono());
        if (!telefono.isEmpty()) {
            String numero = telefono.replaceAll("[\\s-]", "");

            if (
                telefono.length() > 20
                || !numero.matches("^(?:\\+?56)?9\\d{8}$")
            ) {
                error("El teléfono celular no es válido");
            }
        }

        rol(request.tipo());
    }

    private void validarPassword(String password) {
        if (
            password == null
            || password.isBlank()
            || password.length() < 8
        ) {
            error("La contraseña debe tener al menos 8 caracteres");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            error("La contraseña es demasiado larga");
        }
    }

    private boolean runValido(String run) {
        String valor = normalizarRun(run);

        if (!valor.matches("^\\d{6,8}[\\dK]$")) {
            return false;
        }

        String cuerpo = valor.substring(0, valor.length() - 1);
        if (Long.parseLong(cuerpo) == 0) {
            return false;
        }

        int suma = 0;
        int multiplicador = 2;

        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i))
                * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }

        int resultado = 11 - (suma % 11);
        char esperado = resultado == 11
            ? '0'
            : resultado == 10
                ? 'K'
                : Character.forDigit(resultado, 10);

        return valor.charAt(valor.length() - 1) == esperado;
    }

    private void validarTexto(String valor, int maximo, String campo) {
        String texto = limpiar(valor);

        if (texto.isEmpty() || texto.length() > maximo) {
            error(
                campo + " es obligatorio y permite hasta "
                    + maximo + " caracteres"
            );
        }
    }

    private Rol rol(String tipo) {
        String valor = limpiar(tipo).toLowerCase(Locale.ROOT);

        return switch (valor) {
            case "admin", "administrador" -> Rol.ADMIN;
            case "vendedor" -> Rol.VENDEDOR;
            case "cliente" -> Rol.CLIENTE;
            default -> throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Rol de usuario inválido"
            );
        };
    }

    private boolean esUsuarioActual(Usuario usuario) {
        var autenticacion = SecurityContextHolder
            .getContext()
            .getAuthentication();

        return autenticacion != null
            && autenticacion.isAuthenticated()
            && usuario.getEmail().equalsIgnoreCase(
                autenticacion.getName()
            );
    }

    private void protegerUltimoAdministrador(Usuario usuario) {
        if (usuario.getRol() != Rol.ADMIN || !usuario.isActivo()) {
            return;
        }

        boolean existeOtroAdministrador = usuarios.findAll()
            .stream()
            .anyMatch(otro ->
                otro.getRol() == Rol.ADMIN
                    && otro.isActivo()
                    && !otro.getId().equals(usuario.getId())
            );

        if (!existeOtroAdministrador) {
            error("Debe quedar al menos un administrador activo");
        }
    }

    private String normalizarRun(String run) {
        return limpiar(run)
            .replace(".", "")
            .replace("-", "")
            .toUpperCase(Locale.ROOT);
    }

    private String normalizarEmail(String email) {
        return limpiar(email).toLowerCase(Locale.ROOT);
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private void error(String mensaje) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            mensaje
        );
    }
}
