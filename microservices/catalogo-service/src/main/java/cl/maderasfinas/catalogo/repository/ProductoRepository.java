package cl.maderasfinas.catalogo.repository;

import cl.maderasfinas.catalogo.model.Producto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository
    extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigoIgnoreCase(String codigo);

    boolean existsByCategoria_Id(Long categoriaId);
}