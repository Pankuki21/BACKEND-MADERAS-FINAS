package cl.maderasfinas.inventario.repository;

import cl.maderasfinas.inventario.model.Inventario;
import java.util.Optional;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventarioRepository
    extends JpaRepository<Inventario, Long> {

    Optional<Inventario> findByCodigoProductoIgnoreCase(
        String codigoProducto
    );

    boolean existsByCodigoProductoIgnoreCase(String codigoProducto);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i FROM Inventario i
        WHERE LOWER(i.codigoProducto) = LOWER(:codigoProducto)
        """)
    Optional<Inventario> buscarParaActualizar(
        @Param("codigoProducto") String codigoProducto
    );
}