package cl.maderasfinas.usuarios.config;

import cl.maderasfinas.usuarios.model.Rol;
import cl.maderasfinas.usuarios.model.Usuario;
import cl.maderasfinas.usuarios.repository.UsuarioRepository;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UsuariosDatosInicialesConfig {

    @Bean
    CommandLineRunner crearUsuariosIniciales(
        UsuarioRepository usuarios,
        PasswordEncoder passwordEncoder,
        @Value("${app.bootstrap.admin-email:}") String correoAdmin,
        @Value("${app.bootstrap.admin-password:}") String claveAdmin,
        @Value("${app.bootstrap.seller-email:}") String correoVendedor,
        @Value("${app.bootstrap.seller-password:}") String claveVendedor
    ) {
        return args -> {
            crearOActualizarCuentaFija(
                usuarios,
                passwordEncoder,
                correoAdmin,
                claveAdmin,
                "Administración",
                "111111111",
                Rol.ADMIN
            );

            crearOActualizarCuentaFija(
                usuarios,
                passwordEncoder,
                correoVendedor,
                claveVendedor,
                "Vendedor",
                "222222222",
                Rol.VENDEDOR
            );
        };
    }

    private void crearOActualizarCuentaFija(
        UsuarioRepository usuarios,
        PasswordEncoder passwordEncoder,
        String email,
        String password,
        String nombre,
        String run,
        Rol rol
    ) {
        if (
            email == null || email.isBlank()
            || password == null || password.isBlank()
        ) {
            return;
        }

        String correoNormalizado = email.trim().toLowerCase(Locale.ROOT);
        String hash = passwordEncoder.encode(password);

        usuarios.findByEmailIgnoreCase(correoNormalizado)
            .ifPresentOrElse(usuario -> {
                usuario.actualizar(
                    run,
                    nombre,
                    "Maderas Finas",
                    correoNormalizado,
                    rol,
                    "+56911111111",
                    "Región Metropolitana de Santiago",
                    "Santiago",
                    "Casa matriz Maderas Finas"
                );
                usuario.actualizarPassword(hash);
                usuario.activar();
                usuarios.save(usuario);
            }, () -> usuarios.save(new Usuario(
                run,
                nombre,
                "Maderas Finas",
                correoNormalizado,
                hash,
                rol,
                "+56911111111",
                "Región Metropolitana de Santiago",
                "Santiago",
                "Casa matriz Maderas Finas"
            )));
    }
}
