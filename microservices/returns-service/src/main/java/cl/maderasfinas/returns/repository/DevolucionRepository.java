package cl.maderasfinas.returns.repository;

import cl.maderasfinas.returns.model.Devolucion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DevolucionRepository
    extends JpaRepository<Devolucion, Long> {

    List<Devolucion> findAllByOrderByFechaRegistroDesc();

    List<Devolucion> findByVentaIdOrderByFechaRegistroDesc(String ventaId);

    Optional<Devolucion> findByClaveIdempotencia(String claveIdempotencia);
}