package cl.maderasfinas.usuarios.service;

import cl.maderasfinas.usuarios.dto.UsuarioRequest;
import cl.maderasfinas.usuarios.model.Rol;
import cl.maderasfinas.usuarios.model.Usuario;
import cl.maderasfinas.usuarios.repository.UsuarioRepository;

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
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarios;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void createGuardaUsuarioConDatosNormalizados() {
        UsuarioRequest request = solicitudValida();

        when(usuarios.existsByEmailIgnoreCase("ana@gmail.com"))
            .thenReturn(false);
        when(passwordEncoder.encode("Clave1234"))
            .thenReturn("hash");
        when(usuarios.save(any(Usuario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = usuarioService.create(request);

        assertEquals("ana@gmail.com", resultado.getEmail());
        assertEquals("123456785", resultado.getRun());
        assertEquals(Rol.CLIENTE, resultado.getRol());
        assertEquals("hash", resultado.getPasswordHash());
    }

    @Test
    void createRechazaRunInvalido() {
        UsuarioRequest request = new UsuarioRequest(
            "111111110",
            "Ana",
            "Pérez",
            "ana@gmail.com",
            "Clave1234",
            "CLIENTE",
            "+56912345678",
            "Región Metropolitana",
            "Santiago",
            "Calle 123"
        );

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> usuarioService.create(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(usuarios);
    }

    @Test
    void createRechazaCorreoDuplicado() {
        when(usuarios.existsByEmailIgnoreCase("ana@gmail.com"))
            .thenReturn(true);

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> usuarioService.create(solicitudValida())
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(usuarios, never()).save(any());
    }

    private UsuarioRequest solicitudValida() {
        return new UsuarioRequest(
            "12.345.678-5",
            "Ana",
            "Pérez",
            "ANA@gmail.com",
            "Clave1234",
            "cliente",
            "+56912345678",
            "Región Metropolitana",
            "Santiago",
            "Calle 123"
        );
    }
}