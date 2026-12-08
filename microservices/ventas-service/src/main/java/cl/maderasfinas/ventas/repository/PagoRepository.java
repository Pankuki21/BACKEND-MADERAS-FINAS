package cl.maderasfinas.ventas.repository;

import cl.maderasfinas.ventas.model.Pago;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    Optional<Pago> findByVenta_Id(Long ventaId);
}