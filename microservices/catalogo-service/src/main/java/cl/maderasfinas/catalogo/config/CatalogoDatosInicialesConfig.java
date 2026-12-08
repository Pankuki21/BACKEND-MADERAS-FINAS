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

            crearOfertaSiNoExiste(
                productos, "PR007", "Cómoda de roble de seis cajones",
                muebles, "Madera de roble", 10,
                new BigDecimal("299990"), new BigDecimal("359990"),
                7, 2, "comoda-roble-6-cajones.jpg"
            );
            crearOfertaSiNoExiste(
                productos, "PR008", "Centro de entretenimiento de roble",
                muebles, "Madera de roble", 12,
                new BigDecimal("249990"), new BigDecimal("299990"),
                6, 2, "centro-entretenimiento-roble.jpg"
            );
            crearOfertaSiNoExiste(
                productos, "PR009", "Biblioteca modular de nogal",
                oficina, "Madera de nogal", 9,
                new BigDecimal("279990"), new BigDecimal("329990"),
                9, 2, "biblioteca-modular-nogal.jpg"
            );
        };
    }

    private void crearOfertaSiNoExiste(
        ProductoRepository productos,
        String codigo,
        String nombre,
        Categoria categoria,
        String material,
        int tiempo,
        BigDecimal precio,
        BigDecimal precioAnterior,
        int stock,
        int stockCritico,
        String imagen
    ) {
        if (productos.findByCodigoIgnoreCase(codigo).isEmpty()) {
            productos.saveAndFlush(new Producto(
                codigo,
                nombre,
                categoria,
                material,
                tiempo,
                precio,
                stock,
                stockCritico,
                imagen,
                precioAnterior
            ));
        }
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
