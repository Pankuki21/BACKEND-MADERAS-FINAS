package cl.maderasfinas.usuarios.service;

import cl.maderasfinas.usuarios.dto.RegisterRequest;
import cl.maderasfinas.usuarios.model.Rol;
import cl.maderasfinas.usuarios.model.Usuario;
import cl.maderasfinas.usuarios.repository.UsuarioRepository;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarios;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void authenticateDevuelveUsuarioConCredencialesValidas() {
        Usuario usuario = usuarioCliente();

        when(usuarios.findByEmailIgnoreCase("ana@gmail.com"))
            .thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("Clave1234", "hash"))
            .thenReturn(true);

        Usuario resultado = authService.authenticate(
            "ana@gmail.com",
            "Clave1234"
        );

        assertSame(usuario, resultado);
    }

    @Test
    void authenticateRechazaClaveIncorrecta() {
        Usuario usuario = usuarioCliente();

        when(usuarios.findByEmailIgnoreCase("ana@gmail.com"))
            .thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("incorrecta", "hash"))
            .thenReturn(false);

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> authService.authenticate(
                "ana@gmail.com",
                "incorrecta"
            )
        );

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }

    @Test
    void registerCreaCuentaConRolCliente() {
        RegisterRequest request = new RegisterRequest(
            "12345678-5",
            "Ana",
            "Pérez",
            "ANA@gmail.com",
            "Clave1234",
            "+56912345678",
            "Región Metropolitana",
            "Santiago",
            "Calle 123"
        );

        when(usuarios.existsByEmailIgnoreCase("ana@gmail.com"))
            .thenReturn(false);
        when(passwordEncoder.encode("Clave1234"))
            .thenReturn("hash");
        when(usuarios.save(any(Usuario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = authService.register(request);

        assertEquals(Rol.CLIENTE, resultado.getRol());
        assertEquals("ana@gmail.com", resultado.getEmail());
        assertEquals("hash", resultado.getPasswordHash());
    }

    @Test
    void registerAceptaCorreoDeProfesorDuoc() {
        RegisterRequest request = new RegisterRequest(
            "12345678-5",
            "Ana",
            "Pérez",
            "ana@profesor.duoc.cl",
            "Clave1234",
            "+56912345678",
            "Región Metropolitana",
            "Santiago",
            "Calle 123"
        );

        when(usuarios.existsByEmailIgnoreCase("ana@profesor.duoc.cl"))
            .thenReturn(false);
        when(passwordEncoder.encode("Clave1234"))
            .thenReturn("hash");
        when(usuarios.save(any(Usuario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = authService.register(request);

        assertEquals("ana@profesor.duoc.cl", resultado.getEmail());
        assertEquals(Rol.CLIENTE, resultado.getRol());
    }

    @Test
    void registerRechazaCorreoProfesorCl() {
        RegisterRequest request = new RegisterRequest(
            "12345678-5",
            "Ana",
            "Pérez",
            "ana@profesor.cl",
            "Clave1234",
            "+56912345678",
            "Región Metropolitana",
            "Santiago",
            "Calle 123"
        );

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> authService.register(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(usuarios);
    }

    private Usuario usuarioCliente() {
        return new Usuario(
            "123456785",
            "Ana",
            "Pérez",
            "ana@gmail.com",
            "hash",
            Rol.CLIENTE,
            "+56912345678",
            "Región Metropolitana",
            "Santiago",
            "Calle 123"
        );
    }
}
