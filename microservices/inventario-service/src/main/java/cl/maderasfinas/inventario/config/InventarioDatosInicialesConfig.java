package cl.maderasfinas.inventario.config;

import cl.maderasfinas.inventario.model.Inventario;
import cl.maderasfinas.inventario.repository.InventarioRepository;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventarioDatosInicialesConfig {

    @Bean
    CommandLineRunner cargarInventario(
        InventarioRepository inventarios
    ) {
        return args -> {
            List<Inventario> iniciales = List.of(
                new Inventario("PR001", 25, 5),
                new Inventario("PR002", 120, 10),
                new Inventario("PR003", 15, 3),
                new Inventario("PR004", 30, 5),
                new Inventario("PR005", 10, 5),
                new Inventario("PR006", 8, 3)
            );

            for (Inventario inventario : iniciales) {
                if (
                    !inventarios.existsByCodigoProductoIgnoreCase(
                        inventario.getCodigoProducto()
                    )
                ) {
                    inventarios.save(inventario);
                }
            }
        };
    }
}