package cl.maderasfinas.backend.repository;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import cl.maderasfinas.backend.model.Product;

import java.util.Optional;

@Repository
public interface ProductRepository
    extends JpaRepository<Product, Long> {

    Optional<Product> findByCodigoIgnoreCase(
        String codigo
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
        "SELECT p FROM Product p " +
        "WHERE LOWER(p.codigo) = LOWER(:codigo)"
    )
    Optional<Product> findByCodigoForUpdate(
        @Param("codigo") String codigo
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
        "SELECT p FROM Product p WHERE p.id = :id"
    )
    Optional<Product> findByIdForUpdate(
        @Param("id") Long id
    );
}
