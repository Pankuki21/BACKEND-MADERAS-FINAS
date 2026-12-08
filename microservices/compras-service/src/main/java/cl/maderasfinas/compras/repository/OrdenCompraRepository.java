package cl.maderasfinas.compras.repository;

import cl.maderasfinas.compras.model.OrdenCompra;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenCompraRepository
    extends JpaRepository<OrdenCompra, Long> {

    Optional<OrdenCompra> findByNumeroIgnoreCase(String numero);

    boolean existsByProveedor_Id(Long proveedorId);

    List<OrdenCompra> findAllByOrderByFechaCreacionDesc();
}