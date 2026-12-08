package cl.maderasfinas.usuarios.service;

import cl.maderasfinas.usuarios.dto.RegisterRequest;
import cl.maderasfinas.usuarios.model.Rol;
import cl.maderasfinas.usuarios.model.Usuario;
import cl.maderasfinas.usuarios.repository.UsuarioRepository;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
        UsuarioRepository usuarios,
        PasswordEncoder passwordEncoder
    ) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario authenticate(String email, String password) {
        if (email == null || password == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales inválidas"
            );
        }

        Usuario usuario = usuarios
            .findByEmailIgnoreCase(email.trim())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales inválidas"
            ));

        if (
            !usuario.isActivo()
            || !passwordEncoder.matches(
                password,
                usuario.getPasswordHash()
            )
        ) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales inválidas"
            );
        }

        return usuario;
    }

    @Transactional
    public Usuario register(RegisterRequest request) {
        String email = request.email()
            .trim()
            .toLowerCase(Locale.ROOT);

        if (!correoPermitido(email)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El correo debe terminar en @duoc.cl, "
                    + "@profesor.duoc.cl o @gmail.com"
            );
        }

        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo ya está registrado"
            );
        }

        Usuario cliente = new Usuario(
            request.run(),
            request.nombre(),
            request.apellidos(),
            email,
            passwordEncoder.encode(request.password()),
            Rol.CLIENTE,
            request.telefono(),
            request.region(),
            request.comuna(),
            request.direccion()
        );

        return usuarios.save(cliente);
    }

    private boolean correoPermitido(String email) {
        return email.matches(
            "^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$"
        );
    }
}
