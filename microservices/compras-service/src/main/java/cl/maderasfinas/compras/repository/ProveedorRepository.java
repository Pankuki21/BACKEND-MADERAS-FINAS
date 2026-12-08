package cl.maderasfinas.compras.repository;

import cl.maderasfinas.compras.model.Proveedor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorRepository
    extends JpaRepository<Proveedor, Long> {

    Optional<Proveedor> findByRutIgnoreCase(String rut);

    boolean existsByRutIgnoreCase(String rut);
}