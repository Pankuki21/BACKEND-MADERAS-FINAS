package cl.maderasfinas.usuarios.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.maderasfinas.usuarios.model.Rol;
import cl.maderasfinas.usuarios.model.Usuario;
import cl.maderasfinas.usuarios.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

class UsuariosDatosInicialesConfigTest {

    @Test
    void actualizaAdminExistenteQueEstabaComoClienteYAgregaVendedor()
        throws Exception {
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        Usuario adminExistente = new Usuario(
            "123456785",
            "Ana",
            "Pérez",
            "admin@duoc.cl",
            "hash-anterior",
            Rol.CLIENTE,
            "+56912345678",
            "Región Metropolitana de Santiago",
            "Santiago",
            "Dirección anterior"
        );

        when(usuarios.findByEmailIgnoreCase("admin@duoc.cl"))
            .thenReturn(Optional.of(adminExistente));
        when(usuarios.findByEmailIgnoreCase("vendedor@duoc.cl"))
            .thenReturn(Optional.empty());
        when(passwordEncoder.encode(any(String.class)))
            .thenAnswer(invocation -> "hash-" + invocation.getArgument(0));
        when(usuarios.save(any(Usuario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        CommandLineRunner inicializador = new UsuariosDatosInicialesConfig()
            .crearUsuariosIniciales(
                usuarios,
                passwordEncoder,
                "admin@duoc.cl",
                "Admin.123",
                "vendedor@duoc.cl",
                "Vendedor.456"
            );

        inicializador.run();

        assertEquals(Rol.ADMIN, adminExistente.getRol());
        assertEquals("hash-Admin.123", adminExistente.getPasswordHash());
        assertEquals("admin@duoc.cl", adminExistente.getEmail());

        verify(usuarios).save(adminExistente);
        verify(usuarios).save(org.mockito.ArgumentMatchers.argThat(usuario ->
            "vendedor@duoc.cl".equals(usuario.getEmail())
                && usuario.getRol() == Rol.VENDEDOR
                && "hash-Vendedor.456".equals(usuario.getPasswordHash())
        ));
    }
}
