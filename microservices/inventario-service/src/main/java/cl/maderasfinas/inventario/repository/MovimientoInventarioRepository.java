package cl.maderasfinas.inventario.repository;

import cl.maderasfinas.inventario.model.MovimientoInventario;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoInventarioRepository
    extends JpaRepository<MovimientoInventario, Long> {

    List<MovimientoInventario> findAllByOrderByFechaMovimientoDesc();

    List<MovimientoInventario>
    findByCodigoProductoIgnoreCaseOrderByIdDesc(String codigoProducto);

    Optional<MovimientoInventario> findByReferencia(String referencia);

    boolean existsByCodigoProductoIgnoreCase(String codigoProducto);

    boolean existsByCodigoProductoIgnoreCaseAndIdGreaterThan(
        String codigoProducto,
        Long id
    );
}
