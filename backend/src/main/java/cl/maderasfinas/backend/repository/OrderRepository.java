package cl.maderasfinas.backend.repository;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import cl.maderasfinas.backend.model.PurchaseOrder;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository
    extends JpaRepository<PurchaseOrder, Long> {

    @Override
    @EntityGraph(
        attributePaths = {
            "articulos",
            "articulos.producto"
        }
    )
    List<PurchaseOrder> findAll();
      
    @Override
    @EntityGraph(
        attributePaths = {
            "articulos",
            "articulos.producto"
        }
    )
    Optional<PurchaseOrder> findById(Long id);
      
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
        "SELECT p FROM PurchaseOrder p WHERE p.id = :id"
    )
    Optional<PurchaseOrder> findByIdForUpdate(
        @Param("id") Long id
    );
}
