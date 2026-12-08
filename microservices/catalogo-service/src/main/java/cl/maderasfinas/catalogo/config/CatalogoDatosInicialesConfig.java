package cl.maderasfinas.catalogo.config;

import cl.maderasfinas.catalogo.model.Categoria;
import cl.maderasfinas.catalogo.model.Producto;
import cl.maderasfinas.catalogo.repository.CategoriaRepository;
import cl.maderasfinas.catalogo.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogoDatosInicialesConfig {

    @Bean
    CommandLineRunner cargarCatalogo(
        CategoriaRepository categorias,
        ProductoRepository productos
    ) {
        return args -> {
            Categoria muebles = obtenerOCrearCategoria(
                categorias,
                "Muebles",
                "Muebles para el hogar"
            );

            Categoria oficina = obtenerOCrearCategoria(
                categorias,
                "Oficina",
                "Muebles y productos para oficina"
            );

            if (productos.count() == 0) {
                productos.saveAll(List.of(
                    new Producto(
                        "PR001", "Mesa de comedor 6 puestos",
                        muebles, "Madera de roble", 8,
                        new BigDecimal("250000"), 25, 5,
                        "mesa-comedor.jpg"
                    ),
                    new Producto(
                        "PR002", "Silla de comedor",
                        muebles, "Madera de pino", 3,
                        new BigDecimal("65000"), 120, 10,
                        "silla-comedor.jpg"
                    ),
                    new Producto(
                        "PR003", "Escritorio ejecutivo",
                        oficina, "Madera de nogal", 10,
                        new BigDecimal("380000"), 15, 3,
                        "escritorio-ejecutivo.jpg"
                    ),
                    new Producto(
                        "PR004", "Estantería de oficina",
                        oficina, "Madera de pino", 6,
                        new BigDecimal("180000"), 30, 5,
                        "estanteria-oficina.jpg"
                    ),
                    new Producto(
                        "PR005", "Ropero con espejo",
                        muebles, "Madera de roble", 12,
                        new BigDecimal("420000"), 10, 5,
                        "ropero-espejo.jpg"
                    ),
                    new Producto(
                        "PR006", "Mesón de cocina",
                        muebles, "Madera de nogal", 14,
                        new BigDecimal("520000"), 8, 3,
                        "encimera-cocina.jpg"
                    )
                ));
            }
        };
    }

    private Categoria obtenerOCrearCategoria(
        CategoriaRepository categorias,
        String nombre,
        String descripcion
    ) {
        return categorias.findByNombreIgnoreCase(nombre)
            .orElseGet(() ->
                categorias.save(
                    new Categoria(nombre, descripcion, true)
                )
            );
    }
}