package cl.maderasfinas.ventas.repository;

import cl.maderasfinas.ventas.model.Venta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    List<Venta> findAllByOrderByCreadoEnDesc();
    Optional<Venta> findById(Long id);
}