package cl.maderasfinas.reportes.repository;

import cl.maderasfinas.reportes.model.ReporteGuardado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteGuardadoRepository
    extends JpaRepository<ReporteGuardado, Long> {

    List<ReporteGuardado> findAllByOrderByCreadoEnDesc();
}