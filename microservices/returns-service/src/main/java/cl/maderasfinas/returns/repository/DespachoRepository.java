package cl.maderasfinas.returns.repository;

import cl.maderasfinas.returns.model.Despacho;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DespachoRepository extends JpaRepository<Despacho, Long> {

    List<Despacho> findAllByOrderByCreadoEnDesc();

    Optional<Despacho> findByVentaId(String ventaId);

    List<Despacho> findAllByEmailIgnoreCaseOrderByCreadoEnDesc(String email);
}
